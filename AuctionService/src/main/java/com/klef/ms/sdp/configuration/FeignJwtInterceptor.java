package com.klef.ms.sdp.configuration;

import com.klef.ms.sdp.security.ServiceJwtUtil;

import feign.RequestInterceptor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignJwtInterceptor {

    private final ServiceJwtUtil
            serviceJwtUtil;

    public FeignJwtInterceptor(
            ServiceJwtUtil serviceJwtUtil) {

        this.serviceJwtUtil =
                serviceJwtUtil;
    }

    @Bean
    public RequestInterceptor
    requestInterceptor() {

        return requestTemplate ->
                requestTemplate.header(
                        "Authorization",
                        "Bearer "
                                + serviceJwtUtil
                                .generateServiceToken()
                );
    }
}