package com.klef.ms.sdp.client;

import com.klef.ms.sdp.dto.AuctionResponse;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class AuctionClientCircuitBreaker {

    private final AuctionClient auctionClient;
    private final CircuitBreaker circuitBreaker;

    public AuctionClientCircuitBreaker(
            AuctionClient auctionClient,
            CircuitBreakerRegistry circuitBreakerRegistry) {

        this.auctionClient = auctionClient;

        this.circuitBreaker =
                circuitBreakerRegistry
                        .circuitBreaker("auctionService");
    }

    public AuctionResponse getAuctionById(Long id) {

        return circuitBreaker.executeSupplier(
                () -> auctionClient.getAuctionById(id)
        );
    }

    public Boolean validateBid(
            Long id,
            BigDecimal bidAmount) {

        return circuitBreaker.executeSupplier(
                () -> auctionClient.validateBid(
                        id,
                        bidAmount
                )
        );
    }

    public String updateHighestBid(
            Long id,
            Long bidderId,
            BigDecimal bidAmount) {

        return circuitBreaker.executeSupplier(
                () -> auctionClient.updateHighestBid(
                        id,
                        bidderId,
                        bidAmount
                )
        );
    }
}