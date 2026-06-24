package com.guangxi.guangxitravel.config;

import com.guangxi.guangxitravel.filter.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.http.HttpMethod;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.http.HttpStatus;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/error").permitAll()
                .requestMatchers(
                    "/actuator/health",
                    "/actuator/info",
                    "/swagger-ui/**",
                    "/v3/api-docs/**",
                    "/api/auth/login",
                    "/api/auth/register",
                    "/api/test"
                ).permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET,
                    "/api/users/all",
                    "/api/users/count",
                    "/api/announcements/all",
                    "/api/comments/all",
                    "/api/orders/all",
                    "/api/orders/stats",
                    "/api/post-comments/pending",
                    "/api/reports",
                    "/api/reports/pending",
                    "/api/reports/*"
                ).hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST,
                    "/api/announcements",
                    "/api/spots"
                ).hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT,
                    "/api/announcements/*",
                    "/api/cities/*",
                    "/api/comments/*/audit",
                    "/api/post-comments/*/audit",
                    "/api/posts/*/hide",
                    "/api/reports/*/handle",
                    "/api/spots/*",
                    "/api/users/*/role",
                    "/api/users/*/status"
                ).hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE,
                    "/api/announcements/*",
                    "/api/comments/*",
                    "/api/post-comments/*",
                    "/api/posts/*",
                    "/api/reports/*",
                    "/api/spots/*",
                    "/api/users/*"
                ).hasRole("ADMIN")
                .requestMatchers("/api/upload/**").authenticated()
                .requestMatchers(
                    "/api/auth/info",
                    "/api/auth/update",
                    "/api/auth/change-password"
                ).authenticated()
                .anyRequest().permitAll()
            )
            .addFilterBefore(jwtAuthenticationFilter, AuthorizationFilter.class);

        return http.build();
    }
}
