package com.klef.ms.sdp.configuration;

import com.klef.ms.sdp.security.JwtFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .exceptionHandling(exception -> exception

                .authenticationEntryPoint((request, response, authException) -> {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json");
                    response.getWriter().write(
                        "{\"error\":\"Unauthorized - JWT required\"}"
                    );
                })

                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    response.setContentType("application/json");
                    response.getWriter().write(
                        "{\"error\":\"Forbidden - insufficient role\"}"
                    );
                })
            )

            .authorizeHttpRequests(auth -> auth

                // ==========================================
                // PUBLIC AUTHENTICATION ENDPOINTS
                // ==========================================
                .requestMatchers("/auth/**").permitAll()

                // ==========================================
                // SPRING BOOT ERROR ENDPOINT
                // IMPORTANT: prevents real application
                // errors from becoming "JWT required"
                // ==========================================
                .requestMatchers("/error").permitAll()

                // ==========================================
                // SWAGGER
                // ==========================================
                .requestMatchers(
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs/**"
                ).permitAll()

                // ==========================================
                // ACTUATOR
                // ==========================================
                .requestMatchers("/actuator/health").permitAll()

                // ==========================================
                // PROTECTED BUSINESS SERVICES
                // ==========================================
                .requestMatchers(
                    "/auctions/**",
                    "/bids/**",
                    "/payments/**"
                ).authenticated()

                // ==========================================
                // EVERYTHING ELSE
                // ==========================================
                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}