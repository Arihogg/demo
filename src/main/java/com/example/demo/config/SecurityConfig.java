package com.example.demo.config;

import com.example.demo.util.RedirectUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 登录、退出以及评分/评论写接口的访问控制。
 *
 * <p>资料浏览和现有公开 API 保持匿名可访问；所有 POST 到游戏域或 API 的请求
 * 都需要登录，并由 Spring Security 默认开启 CSRF 防护。</p>
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/games/**", "/api/**").authenticated()
                        .anyRequest().permitAll())
                .exceptionHandling(exception -> exception.accessDeniedPage("/403"))
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .successHandler(loginSuccessHandler())
                        .failureHandler(loginFailureHandler())
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                        .permitAll())
                .csrf(Customizer.withDefaults());
        return http.build();
    }

    private AuthenticationSuccessHandler loginSuccessHandler() {
        return (request, response, authentication) -> {
            String redirect = request.getParameter("redirect");
            response.sendRedirect(RedirectUtils.safeLocal(redirect, "/"));
        };
    }

    private AuthenticationFailureHandler loginFailureHandler() {
        return (request, response, exception) -> {
            String redirect = request.getParameter("redirect");
            String target = "/login?error";
            if (RedirectUtils.isSafeLocal(redirect)) {
                target += "&redirect=" + URLEncoder.encode(redirect, StandardCharsets.UTF_8);
            }
            response.sendRedirect(target);
        };
    }
}
