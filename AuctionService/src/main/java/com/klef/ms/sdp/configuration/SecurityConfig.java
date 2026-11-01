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

    public SecurityConfig(
            JwtFilter jwtFilter) {

        this.jwtFilter =
                jwtFilter;
    }

    @Bean
    public SecurityFilterChain
    securityFilterChain(
            HttpSecurity http)
            throws Exception {

        http
                .csrf(
                        csrf ->
                                csrf.disable()
                )

                .sessionManagement(
                        session ->
                                session.sessionCreationPolicy(
                                        SessionCreationPolicy.STATELESS
                                )
                )

                .exceptionHandling(
                        exception ->
                                exception

                                        .authenticationEntryPoint(
                                                (
                                                        request,
                                                        response,
                                                        authException
                                                ) -> {

                                                    response.setStatus(
                                                            HttpServletResponse.SC_UNAUTHORIZED
                                                    );

                                                    response.setContentType(
                                                            "text/plain"
                                                    );

                                                    response.getWriter()
                                                            .write(
                                                                    "Unauthorized"
                                                            );
                                                }
                                        )

                                        .accessDeniedHandler(
                                                (
                                                        request,
                                                        response,
                                                        accessDeniedException
                                                ) -> {

                                                    response.setStatus(
                                                            HttpServletResponse.SC_FORBIDDEN
                                                    );

                                                    response.setContentType(
                                                            "text/plain"
                                                    );

                                                    response.getWriter()
                                                            .write(
                                                                    "Forbidden"
                                                            );
                                                }
                                        )
                )

                .authorizeHttpRequests(
                        auth -> auth

                                .requestMatchers(
                                        "/swagger-ui/**",
                                        "/v3/api-docs/**",
                                        "/swagger-ui.html"
                                )
                                .permitAll()

                                .requestMatchers(
                                        "/actuator/health",
                                        "/actuator/health/**"
                                )
                                .permitAll()

                                .requestMatchers(
                                        "/actuator/circuitbreakers",
                                        "/actuator/circuitbreakers/**",
                                        "/actuator/circuitbreakerevents",
                                        "/actuator/circuitbreakerevents/**"
                                )
                                .permitAll()

                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/auctions",
                                        "/auctions/{id}",
                                        "/auctions/status/{status}"
                                )
                                .hasAnyRole(
                                        "USER",
                                        "ADMIN",
                                        "SERVICE"
                                )

                                /*
                                 * Internal endpoint used
                                 * by BiddingService.
                                 */
                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/auctions/{id}/validate-bid"
                                )
                                .hasRole(
                                        "SERVICE"
                                )

                                /*
                                 * Only BiddingService
                                 * may update highest bid.
                                 */
                                .requestMatchers(
                                        HttpMethod.PUT,
                                        "/auctions/{id}/bid"
                                )
                                .hasRole(
                                        "SERVICE"
                                )

                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/auctions"
                                )
                                .hasRole(
                                        "ADMIN"
                                )

                                .requestMatchers(
                                        HttpMethod.PUT,
                                        "/auctions/{id}"
                                )
                                .hasRole(
                                        "ADMIN"
                                )

                                .requestMatchers(
                                        HttpMethod.PUT,
                                        "/auctions/{id}/start"
                                )
                                .hasRole(
                                        "ADMIN"
                                )

                                .requestMatchers(
                                        HttpMethod.PUT,
                                        "/auctions/{id}/close"
                                )
                                .hasRole(
                                        "ADMIN"
                                )

                                .anyRequest()
                                .authenticated()
                )

                .addFilterBefore(
                        jwtFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}