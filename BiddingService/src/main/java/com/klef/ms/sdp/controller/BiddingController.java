package com.klef.ms.sdp.controller;

import com.klef.ms.sdp.dto.BidRequest;
import com.klef.ms.sdp.dto.BidResponse;
import com.klef.ms.sdp.service.BiddingService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bids")
@RequiredArgsConstructor
public class BiddingController {

    private final BiddingService
            biddingService;

    @PostMapping
    public ResponseEntity<BidResponse>
    placeBid(
            @Valid
            @RequestBody
            BidRequest request,
            Authentication authentication) {

        if (authentication == null
                || authentication
                .getDetails() == null) {

            throw new IllegalArgumentException(
                    "Authenticated user ID is missing from token"
            );
        }

        Long authenticatedUserId =
                (Long)
                        authentication
                                .getDetails();

        /*
         * JWT user ID is authoritative.
         * Ignore any bidderId supplied
         * by the client.
         */
        request.setBidderId(
                authenticatedUserId
        );

        return new ResponseEntity<>(
                biddingService
                        .placeBid(request),
                HttpStatus.CREATED
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<BidResponse>
    getBidById(
            @PathVariable
            Long id) {

        return ResponseEntity.ok(
                biddingService
                        .getBidById(id)
        );
    }

    @GetMapping("/auction/{auctionId}")
    public ResponseEntity<List<BidResponse>>
    getBidsByAuction(
            @PathVariable
            Long auctionId) {

        return ResponseEntity.ok(
                biddingService
                        .getBidsByAuction(
                                auctionId
                        )
        );
    }

    @GetMapping(
            "/auction/{auctionId}/highest"
    )
    public ResponseEntity<BidResponse>
    getHighestBid(
            @PathVariable
            Long auctionId) {

        return ResponseEntity.ok(
                biddingService
                        .getHighestBid(
                                auctionId
                        )
        );
    }
}