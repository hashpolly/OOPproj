package com.fleet.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RoleAccessInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path = request.getRequestURI();
        String method = request.getMethod();
        if (!path.startsWith("/api/") || path.startsWith("/api/auth/")) return true;

        boolean publicCatalog = method.equals("GET")
                && (path.equals("/api/vehicles") || path.startsWith("/api/vehicles/")
                    || path.equals("/api/equipment"));
        if (publicCatalog) return true;

        HttpSession session = request.getSession(false);
        String role = session == null ? null : (String) session.getAttribute("role");
        String username = session == null ? null : (String) session.getAttribute("username");
        if (role == null || username == null) {
            writeError(response, HttpServletResponse.SC_UNAUTHORIZED,
                    "Для выполнения действия войдите в систему");
            return false;
        }
        if (role.equals("ADMIN")) return true;
        if (role.equals("USER") && method.equals("POST") && path.equals("/api/maintenance")) return true;

        writeError(response, HttpServletResponse.SC_FORBIDDEN,
                "Недостаточно прав для выполнения действия");
        return false;
    }

    private void writeError(HttpServletResponse response, int status, String message) throws Exception {
        response.setStatus(status);
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json");
        response.getWriter().write("{\"status\":" + status + ",\"message\":\"" + message + "\"}");
    }
}
