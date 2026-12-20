package com.fleet.service;

import com.fleet.exception.AuthenticationFailedException;
import com.fleet.exception.ValidationException;
import com.fleet.model.UserAccount;
import com.fleet.repository.UserAccountRepository;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Locale;

@Service
public class AuthService {
    private static final int ITERATIONS = 210_000;
    private static final int KEY_LENGTH = 256;
    private static final SecureRandom RANDOM = new SecureRandom();
    private final UserAccountRepository repository;

    public AuthService(UserAccountRepository repository) {
        this.repository = repository;
    }

    public UserAccount authenticate(String username, String password) {
        if (username == null || password == null) {
            throw new ValidationException("Введите имя пользователя и пароль");
        }
        UserAccount account = repository.findByUsername(username.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new AuthenticationFailedException("Неверное имя пользователя или пароль"));
        if (!verifyPassword(password, account.passwordHash())) {
            throw new AuthenticationFailedException("Неверное имя пользователя или пароль");
        }
        return account;
    }

    public void ensureAdmin(String username, String password) {
        String cleanUsername = validateCredentials(username, password);
        if (repository.findByUsername(cleanUsername).isEmpty()) {
            repository.save(new UserAccount(cleanUsername, hashPassword(password), "ADMIN"));
        }
    }

    public void ensureUser(String username, String password) {
        String cleanUsername = validateCredentials(username, password);
        if (repository.findByUsername(cleanUsername).isEmpty()) {
            repository.save(new UserAccount(cleanUsername, hashPassword(password), "USER"));
        }
    }

    private String validateCredentials(String username, String password) {
        if (username == null || !username.trim().matches("[A-Za-z0-9._-]{3,40}")) {
            throw new ValidationException("Имя пользователя: от 3 до 40 символов (латиница, цифры, . _ -)");
        }
        if (password == null || password.length() < 8 || password.length() > 200) {
            throw new ValidationException("Пароль должен содержать от 8 до 200 символов");
        }
        return username.trim().toLowerCase(Locale.ROOT);
    }

    private String hashPassword(String password) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        byte[] hash = derive(password, salt);
        return ITERATIONS + ":" + Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(hash);
    }

    private boolean verifyPassword(String password, String encoded) {
        try {
            String[] parts = encoded.split(":", 3);
            int iterations = Integer.parseInt(parts[0]);
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expected = Base64.getDecoder().decode(parts[2]);
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, expected.length * 8);
            byte[] actual = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            spec.clearPassword();
            return MessageDigest.isEqual(expected, actual);
        } catch (Exception ex) {
            return false;
        }
    }

    private byte[] derive(String password, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            spec.clearPassword();
            return hash;
        } catch (Exception ex) {
            throw new IllegalStateException("Не удалось защитить пароль", ex);
        }
    }
}
