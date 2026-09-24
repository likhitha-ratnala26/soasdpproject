package com.klef.ms.sdp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class WinnerResponse {

    private Long auctionId;
    private Long winnerId;
    private BigDecimal winningBid;
    private String status;
}