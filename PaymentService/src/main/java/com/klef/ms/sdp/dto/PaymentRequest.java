package com.klef.ms.sdp.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import lombok.Data;

@Data
public class PaymentRequest {

    @NotNull(message = "Auction ID is required")
    @Positive(message = "Auction ID must be positive")
    private Long auctionId;

    @NotNull(message = "User ID is required")
    @Positive(message = "User ID must be positive")
    private Long userId;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;

    @NotNull(message = "Winner ID is required")
    @Positive(message = "Winner ID must be positive")
    private Long winnerId;

    @NotNull(message = "Auction status is required")
    private String auctionStatus;
}