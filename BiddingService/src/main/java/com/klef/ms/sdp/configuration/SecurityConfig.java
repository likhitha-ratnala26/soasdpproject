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
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .exceptionHandling(exception -> exception

                .authenticationEntryPoint(
                    (request, response, authException) -> {
                        response.setStatus(
                            HttpServletResponse.SC_UNAUTHORIZED
                        );
                        response.setContentType("text/plain");
                        response.getWriter().write("Unauthorized");
                    }
                )

                .accessDeniedHandler(
                    (request, response, accessDeniedException) -> {
                        response.setStatus(
                            HttpServletResponse.SC_FORBIDDEN
                        );
                        response.setContentType("text/plain");
                        response.getWriter().write("Forbidden");
                    }
                )
            )

            .authorizeHttpRequests(auth -> auth

                // Swagger
                .requestMatchers(
                    "/swagger-ui/**",
                    "/v3/api-docs/**",
                    "/swagger-ui.html"
                ).permitAll()

                // Actuator health
                .requestMatchers(
                    "/actuator/health",
                    "/actuator/health/**"
                ).permitAll()

                // Circuit Breaker monitoring
                .requestMatchers(
                    "/actuator/circuitbreakers",
                    "/actuator/circuitbreakers/**",
                    "/actuator/circuitbreakerevents",
                    "/actuator/circuitbreakerevents/**"
                ).permitAll()

                // USER + ADMIN: View individual bid
                .requestMatchers(
                    HttpMethod.GET,
                    "/bids/{id}"
                ).hasAnyRole("USER", "ADMIN")

                // USER + ADMIN: View bids for auction
                .requestMatchers(
                    HttpMethod.GET,
                    "/bids/auction/{auctionId}"
                ).hasAnyRole("USER", "ADMIN")

                // USER + ADMIN: View highest bid
                .requestMatchers(
                    HttpMethod.GET,
                    "/bids/auction/{auctionId}/highest"
                ).hasAnyRole("USER", "ADMIN")

                // USER + ADMIN: Place bid
                .requestMatchers(
                    HttpMethod.POST,
                    "/bids"
                ).hasAnyRole("USER", "ADMIN")

                // All other endpoints require authentication
                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}