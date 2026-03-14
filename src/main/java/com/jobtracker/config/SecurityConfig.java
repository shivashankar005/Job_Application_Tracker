package com.jobtracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.io.IOException;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/login", "/register", "/user/login", "/admin/login", "/admin/register", "/perform_login", "/css/**",
                        "/js/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/jobs/**", "/applications/**", "/user/**").hasRole("USER")
                .anyRequest().authenticated()
                )
                .formLogin(form -> form
                .loginPage("/user/login")
                .loginProcessingUrl("/perform_login")
                .successHandler(this::onLoginSuccess)
                .failureHandler((request, response, exception) -> {
                    String loginType = request.getParameter("loginType");
                    if ("admin".equalsIgnoreCase(loginType)) {
                        response.sendRedirect("/admin/login?error=true");
                    } else {
                        response.sendRedirect("/user/login?error=true");
                    }
                })
                .permitAll()
                )
                .logout(logout -> logout
                .logoutSuccessUrl("/user/login?logout=true")
                .permitAll()
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private void onLoginSuccess(jakarta.servlet.http.HttpServletRequest request,
            jakarta.servlet.http.HttpServletResponse response,
            Authentication authentication) throws IOException {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));

        if (isAdmin) {
            response.sendRedirect("/admin/dashboard");
        } else {
            response.sendRedirect("/user/dashboard");
        }
    }
}
