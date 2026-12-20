package com.fleet.config;

import com.fleet.model.DiagnosticTool;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import com.fleet.service.AuthService;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class AppConfig implements WebMvcConfigurer {

    private final RoleAccessInterceptor roleAccessInterceptor;

    public AppConfig(RoleAccessInterceptor roleAccessInterceptor) {
        this.roleAccessInterceptor = roleAccessInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(roleAccessInterceptor);
    }

    @Bean
    public DiagnosticTool diagnosticTool() {
        return new DiagnosticTool("Bosch Scanner");
    }

    @Bean
    public ApplicationRunner createDefaultAdmin(AuthService authService,
                                                @Value("${app.admin.username:admin}") String username,
                                                @Value("${app.admin.password:admin12345}") String password,
                                                @Value("${app.user.username:user}") String userName,
                                                @Value("${app.user.password:user12345}") String userPassword) {
        return args -> {
            authService.ensureAdmin(username, password);
            authService.ensureUser(userName, userPassword);
        };
    }
}
