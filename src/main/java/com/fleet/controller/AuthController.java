package com.fleet.controller;

import com.fleet.dto.AuthRequestDto;
import com.fleet.dto.AuthResponseDto;
import com.fleet.model.UserAccount;
import com.fleet.service.AuthService;
import com.fleet.exception.ValidationException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public AuthResponseDto login(@RequestBody AuthRequestDto dto, HttpServletRequest request) {
        if (dto == null) throw new ValidationException("Введите имя пользователя и пароль");
        return establishSession(authService.authenticate(dto.username(), dto.password()), request);
    }

    @GetMapping("/me")
    public AuthResponseDto currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("username") == null) {
            return null;
        }
        return new AuthResponseDto((String) session.getAttribute("username"),
                (String) session.getAttribute("role"));
    }

    @PostMapping("/logout")
    public Map<String, String> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        return Map.of("message", "Вы вышли из системы");
    }

    private AuthResponseDto establishSession(UserAccount account, HttpServletRequest request) {
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) oldSession.invalidate();
        HttpSession session = request.getSession(true);
        session.setAttribute("username", account.username());
        session.setAttribute("role", account.role());
        return new AuthResponseDto(account.username(), account.role());
    }
}
