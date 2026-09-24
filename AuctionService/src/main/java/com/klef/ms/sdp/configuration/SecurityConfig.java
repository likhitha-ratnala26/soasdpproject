package com.klef.ms.sdp.configuration;

import com.klef.ms.sdp.security.JwtFilter;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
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
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            // =========================
            // CSRF
            // =========================
            .csrf(csrf -> csrf.disable())

            // =========================
            // Stateless JWT session
            // =========================
            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            // =========================
            // Authentication failure
            // 401 Unauthorized
            // =========================
            .exceptionHandling(exception -> exception

                .authenticationEntryPoint(
                    (request, response, authException) -> {

                        response.setStatus(
                            HttpServletResponse.SC_UNAUTHORIZED
                        );

                        response.setContentType(
                            "text/plain"
                        );

                        response.getWriter().write(
                            "Unauthorized"
                        );
                    }
                )

                // =========================
                // Authorization failure
                // 403 Forbidden
                // =========================
                .accessDeniedHandler(
                    (request, response, accessDeniedException) -> {

                        response.setStatus(
                            HttpServletResponse.SC_FORBIDDEN
                        );

                        response.setContentType(
                            "text/plain"
                        );

                        response.getWriter().write(
                            "Forbidden"
                        );
                    }
                )
            )

            // =========================
            // Authorization rules
            // =========================
            .authorizeHttpRequests(auth -> auth

                // Swagger
                .requestMatchers(
                    "/swagger-ui/**",
                    "/v3/api-docs/**",
                    "/swagger-ui.html"
                ).permitAll()

                // Actuator
                .requestMatchers(
                    "/actuator/health"
                ).permitAll()

                // USER + ADMIN
                // View auctions
                .requestMatchers(
                    HttpMethod.GET,
                    "/auctions",
                    "/auctions/{id}",
                    "/auctions/status/{status}"
                ).hasAnyRole("USER", "ADMIN")

                // USER + ADMIN
                // Validate bid
                .requestMatchers(
                    HttpMethod.GET,
                    "/auctions/{id}/validate-bid"
                ).hasAnyRole("USER", "ADMIN")

                // USER + ADMIN
                // Place bid
                .requestMatchers(
                    HttpMethod.PUT,
                    "/auctions/{id}/bid"
                ).hasAnyRole("USER", "ADMIN")

                // ADMIN ONLY
                // Create auction
                .requestMatchers(
                    HttpMethod.POST,
                    "/auctions"
                ).hasRole("ADMIN")

                // ADMIN ONLY
                // Update auction
                .requestMatchers(
                    HttpMethod.PUT,
                    "/auctions/{id}"
                ).hasRole("ADMIN")

                // ADMIN ONLY
                // Start auction
                .requestMatchers(
                    HttpMethod.PUT,
                    "/auctions/{id}/start"
                ).hasRole("ADMIN")

                // ADMIN ONLY
                // Close auction
                .requestMatchers(
                    HttpMethod.PUT,
                    "/auctions/{id}/close"
                ).hasRole("ADMIN")

                // Everything else requires authentication
                .anyRequest().authenticated()
            )

            // =========================
            // JWT Filter
            // =========================
            .addFilterBefore(
                jwtFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}