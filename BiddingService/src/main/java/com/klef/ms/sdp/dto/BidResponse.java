package com.klef.ms.sdp.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BidResponse {

    private Long id;
    private Long auctionId;
    private Long bidderId;
    private BigDecimal bidAmount;
    private LocalDateTime bidTime;
}