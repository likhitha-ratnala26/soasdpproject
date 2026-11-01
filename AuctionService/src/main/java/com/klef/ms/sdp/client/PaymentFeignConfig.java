package com.klef.ms.sdp.client;

import com.klef.ms.sdp.security.ServiceJwtUtil;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;

public class PaymentFeignConfig {

    @Bean
    public RequestInterceptor paymentServiceInterceptor(
            ServiceJwtUtil serviceJwtUtil) {

        return requestTemplate -> {

            String serviceToken =
                    serviceJwtUtil.generateServiceToken();

            requestTemplate.header(
                    "Authorization",
                    "Bearer " + serviceToken
            );
        };
    }
}