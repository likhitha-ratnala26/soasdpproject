package com.klef.ms.sdp.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.klef.ms.sdp.dto.PaymentRequest;
import com.klef.ms.sdp.dto.PaymentResponse;
import com.klef.ms.sdp.service.PaymentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping("/makepayment")
    public ResponseEntity<PaymentResponse> makePayment(
            @Valid @RequestBody PaymentRequest request) {

        return new ResponseEntity<>(
                service.makePayment(request),
                HttpStatus.CREATED
        );
    }

    @GetMapping("/displayallpayments")
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {

        return ResponseEntity.ok(service.getAllPayments());
    }

    @GetMapping("/{auctionId}")
    public ResponseEntity<PaymentResponse> getPaymentByAuctionId(
            @PathVariable Long auctionId) {

        return ResponseEntity.ok(
                service.getPaymentByAuctionId(auctionId)
        );
    }
}