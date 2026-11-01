package com.klef.ms.sdp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentRequest {

    private Long auctionId;

    private Long userId;

    private BigDecimal amount;

    private Long winnerId;

    private String auctionStatus;
}