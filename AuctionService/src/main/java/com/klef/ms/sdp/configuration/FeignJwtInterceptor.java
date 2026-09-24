package com.klef.ms.sdp.configuration;

import com.klef.ms.sdp.security.ServiceJwtUtil;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class FeignJwtInterceptor {

    private final ServiceJwtUtil serviceJwtUtil;

    public FeignJwtInterceptor(ServiceJwtUtil serviceJwtUtil) {
        this.serviceJwtUtil = serviceJwtUtil;
    }

    @Bean
    public RequestInterceptor requestInterceptor() {

        return requestTemplate -> {

            ServletRequestAttributes attributes =
                    (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();

            // Normal HTTP request
            if (attributes != null) {

                HttpServletRequest request = attributes.getRequest();

                String authorization =
                        request.getHeader("Authorization");

                if (authorization != null &&
                        authorization.startsWith("Bearer ")) {

                    requestTemplate.header(
                            "Authorization",
                            authorization
                    );

                    return;
                }
            }

            // No HTTP request = scheduler/service call
            String serviceToken =
                    serviceJwtUtil.generateServiceToken();

            requestTemplate.header(
                    "Authorization",
                    "Bearer " + serviceToken
            );
        };
    }
}