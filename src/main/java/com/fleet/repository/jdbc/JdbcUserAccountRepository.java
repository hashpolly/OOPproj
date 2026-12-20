package com.fleet.repository.jdbc;

import com.fleet.model.UserAccount;
import com.fleet.repository.UserAccountRepository;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JdbcUserAccountRepository implements UserAccountRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcUserAccountRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<UserAccount> findByUsername(String username) {
        try {
            return Optional.ofNullable(jdbcTemplate.queryForObject(
                    "SELECT username, password_hash, role FROM user_accounts WHERE username = ?",
                    (rs, rowNum) -> new UserAccount(rs.getString("username"),
                            rs.getString("password_hash"), rs.getString("role")), username));
        } catch (EmptyResultDataAccessException ex) {
            return Optional.empty();
        }
    }

    @Override
    public UserAccount save(UserAccount account) {
        jdbcTemplate.update("INSERT INTO user_accounts (username, password_hash, role) VALUES (?, ?, ?)",
                account.username(), account.passwordHash(), account.role());
        return account;
    }
}
