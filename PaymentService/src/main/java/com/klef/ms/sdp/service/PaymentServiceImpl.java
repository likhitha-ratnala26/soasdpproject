package com.klef.ms.sdp.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    @Transactional
    public PaymentResponse makePayment(PaymentRequest request) {

        // Payment is allowed only after auction is CLOSED
        if (!"CLOSED".equalsIgnoreCase(request.getAuctionStatus())) {
            throw new IllegalArgumentException(
                    "Payment is allowed only after the auction is CLOSED"
            );
        }

        // Winner must be finalized
        if (request.getWinnerId() == null) {
            throw new IllegalArgumentException(
                    "Payment cannot be processed because the winner is not finalized"
            );
        }

        // Payment user must be the finalized winner
        if (!request.getWinnerId().equals(request.getUserId())) {
            throw new IllegalArgumentException(
                    "Payment user must be the finalized auction winner"
            );
        }

        // Idempotency check
        return repository.findByAuctionId(request.getAuctionId())
                .map(existingPayment -> {

                    if (!existingPayment.getUserId()
                            .equals(request.getUserId())) {

                        throw new IllegalStateException(
                                "A payment already exists for this auction"
                        );
                    }

                    if (existingPayment.getAmount()
                            .compareTo(request.getAmount()) != 0) {

                        throw new IllegalStateException(
                                "A payment already exists with a different amount"
                        );
                    }

                    // Same request again → return existing payment
                    return mapToResponse(existingPayment);
                })
                .orElseGet(() -> {

                    Payment payment = Payment.builder()
                            .auctionId(request.getAuctionId())
                            .userId(request.getUserId())
                            .amount(request.getAmount())
                            .paymentMethod("ONLINE")
                            .status("SUCCESS")
                            .paymentDate(LocalDateTime.now())
                            .build();

                    Payment savedPayment =
                            repository.save(payment);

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
                                "Payment not found for Auction ID: "
                                        + auctionId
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