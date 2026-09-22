package com.klef.ms.sdp.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.klef.ms.sdp.dto.PaymentRequest;
import com.klef.ms.sdp.dto.PaymentResponse;
import com.klef.ms.sdp.entity.Payment;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.repository.PaymentRepository;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository repository;

    public PaymentServiceImpl(PaymentRepository repository) {
        this.repository = repository;
    }

    @Override
    public PaymentResponse makePayment(PaymentRequest request) {

        return repository.findByAuctionId(request.getAuctionId())
                .map(this::mapToResponse)
                .orElseGet(() -> {

                    Payment payment = Payment.builder()
                            .auctionId(request.getAuctionId())
                            .userId(request.getUserId())
                            .amount(request.getAmount())
                            .paymentMethod("ONLINE")
                            .status("SUCCESS")
                            .paymentDate(LocalDateTime.now())
                            .build();

                    Payment savedPayment = repository.save(payment);

                    return mapToResponse(savedPayment);
                });
    }

    @Override
    public List<PaymentResponse> getAllPayments() {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    public PaymentResponse getPaymentByAuctionId(Long auctionId) {

        Payment payment = repository.findByAuctionId(auctionId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Payment not found for Auction ID: " + auctionId
                        )
                );

        return mapToResponse(payment);
    }

    private PaymentResponse mapToResponse(Payment payment) {

        return PaymentResponse.builder()
                .pid(payment.getPid())
                .auctionId(payment.getAuctionId())
                .userId(payment.getUserId())
                .amount(payment.getAmount())
                .paymentMethod(payment.getPaymentMethod())
                .status(payment.getStatus())
                .paymentDate(payment.getPaymentDate())
                .build();
    }
}