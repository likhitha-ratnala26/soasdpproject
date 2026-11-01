package com.klef.ms.sdp.service;

import com.klef.ms.sdp.dto.PaymentRequest;
import com.klef.ms.sdp.dto.PaymentResponse;
import com.klef.ms.sdp.entity.Payment;
import com.klef.ms.sdp.repository.PaymentRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceImplTest {

    @Mock
    private PaymentRepository paymentRepository;

    private PaymentServiceImpl paymentService;

    @BeforeEach
    void setUp() {

        paymentService =
                new PaymentServiceImpl(
                        paymentRepository
                );
    }

    @Test
    void processWinnerPaymentSuccessfully() {

        PaymentRequest request =
                createValidPaymentRequest();

        when(
                paymentRepository
                        .findByAuctionId(1L)
        ).thenReturn(
                Optional.empty()
        );

        when(
                paymentRepository.save(
                        any(Payment.class)
                )
        ).thenAnswer(invocation -> {

            Payment payment =
                    invocation.getArgument(0);

            payment.setPid(100L);

            return payment;
        });

        PaymentResponse response =
                paymentService
                        .makePayment(request);

        assertNotNull(response);

        assertEquals(
                100L,
                response.getPid()
        );

        assertEquals(
                1L,
                response.getAuctionId()
        );

        assertEquals(
                10L,
                response.getUserId()
        );

        assertEquals(
                "SUCCESS",
                response.getStatus()
        );

        assertEquals(
                "ONLINE",
                response.getPaymentMethod()
        );
    }

    @Test
    void paymentShouldRejectOpenAuction() {

        PaymentRequest request =
                createValidPaymentRequest();

        request.setAuctionStatus(
                "ACTIVE"
        );

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () ->
                                paymentService
                                        .makePayment(request)
                );

        assertEquals(
                "Payment is allowed only after the auction is CLOSED",
                exception.getMessage()
        );

        verify(
                paymentRepository,
                never()
        ).save(any(Payment.class));
    }

    @Test
    void paymentShouldRejectNonWinner() {

        PaymentRequest request =
                createValidPaymentRequest();

        request.setUserId(20L);
        request.setWinnerId(10L);

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () ->
                                paymentService
                                        .makePayment(request)
                );

        assertEquals(
                "Payment user must be the finalized auction winner",
                exception.getMessage()
        );
    }

    @Test
    void duplicatePaymentShouldReturnExistingPayment() {

        PaymentRequest request =
                createValidPaymentRequest();

        Payment existing =
                Payment.builder()
                        .pid(50L)
                        .auctionId(1L)
                        .userId(10L)
                        .amount(
                                new BigDecimal(
                                        "2500"
                                )
                        )
                        .paymentMethod(
                                "ONLINE"
                        )
                        .status(
                                "SUCCESS"
                        )
                        .paymentDate(
                                LocalDateTime.now()
                        )
                        .build();

        when(
                paymentRepository
                        .findByAuctionId(1L)
        ).thenReturn(
                Optional.of(existing)
        );

        PaymentResponse response =
                paymentService
                        .makePayment(request);

        assertEquals(
                50L,
                response.getPid()
        );

        verify(
                paymentRepository,
                never()
        ).save(any(Payment.class));
    }

    @Test
    void duplicatePaymentWithDifferentWinnerShouldFail() {

        PaymentRequest request =
                createValidPaymentRequest();

        Payment existing =
                Payment.builder()
                        .pid(50L)
                        .auctionId(1L)
                        .userId(99L)
                        .amount(
                                new BigDecimal(
                                        "2500"
                                )
                        )
                        .paymentMethod(
                                "ONLINE"
                        )
                        .status(
                                "SUCCESS"
                        )
                        .paymentDate(
                                LocalDateTime.now()
                        )
                        .build();

        when(
                paymentRepository
                        .findByAuctionId(1L)
        ).thenReturn(
                Optional.of(existing)
        );

        assertThrows(
                IllegalStateException.class,
                () ->
                        paymentService
                                .makePayment(request)
        );
    }

    private PaymentRequest
    createValidPaymentRequest() {

        PaymentRequest request =
                new PaymentRequest();

        request.setAuctionId(1L);
        request.setUserId(10L);

        request.setAmount(
                new BigDecimal("2500")
        );

        request.setWinnerId(10L);
        request.setAuctionStatus("CLOSED");

        return request;
    }
}