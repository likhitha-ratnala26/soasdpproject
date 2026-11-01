package com.klef.ms.sdp.client;

import com.klef.ms.sdp.dto.PaymentRequest;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.stereotype.Service;

@Service
public class PaymentClientCircuitBreaker {

    private final PaymentClient paymentClient;
    private final CircuitBreaker circuitBreaker;

    public PaymentClientCircuitBreaker(
            PaymentClient paymentClient,
            CircuitBreakerRegistry circuitBreakerRegistry) {

        this.paymentClient = paymentClient;

        this.circuitBreaker =
                circuitBreakerRegistry
                        .circuitBreaker("paymentService");
    }

    public void createPayment(PaymentRequest request) {

        circuitBreaker.executeRunnable(
                () -> paymentClient.createPayment(request)
        );
    }
}