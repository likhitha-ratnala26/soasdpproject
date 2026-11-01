package com.klef.ms.sdp.service;

import com.klef.ms.sdp.client.AuctionClientCircuitBreaker;
import com.klef.ms.sdp.dto.AuctionResponse;
import com.klef.ms.sdp.dto.BidRequest;
import com.klef.ms.sdp.dto.BidResponse;
import com.klef.ms.sdp.entity.Bid;
import com.klef.ms.sdp.exception.InvalidBidException;
import com.klef.ms.sdp.exception.ResourceNotFoundException;
import com.klef.ms.sdp.repository.BidRepository;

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
class BiddingServiceImplTest {

    @Mock
    private BidRepository bidRepository;

    @Mock
    private AuctionClientCircuitBreaker auctionClientCircuitBreaker;

    private BiddingServiceImpl biddingService;

    @BeforeEach
    void setUp() {

        biddingService =
                new BiddingServiceImpl(
                        bidRepository,
                        auctionClientCircuitBreaker
                );
    }

    @Test
    void placeBidSuccessfully() {

        BidRequest request =
                new BidRequest();

        request.setAuctionId(1L);
        request.setBidderId(10L);

        request.setBidAmount(
                new BigDecimal("1500")
        );

        AuctionResponse auction =
                new AuctionResponse();

        auction.setId(1L);
        auction.setStatus("ACTIVE");

        auction.setCurrentBid(
                new BigDecimal("1000")
        );

        when(
                auctionClientCircuitBreaker
                        .getAuctionById(1L)
        ).thenReturn(auction);

        when(
                auctionClientCircuitBreaker
                        .validateBid(
                                1L,
                                new BigDecimal("1500")
                        )
        ).thenReturn(true);

        when(
                auctionClientCircuitBreaker
                        .updateHighestBid(
                                1L,
                                10L,
                                new BigDecimal("1500")
                        )
        ).thenReturn(
                "Bid updated successfully"
        );

        when(
                bidRepository.save(
                        any(Bid.class)
                )
        ).thenAnswer(invocation -> {

            Bid bid =
                    invocation.getArgument(0);

            bid.setId(100L);

            bid.setBidTime(
                    LocalDateTime.now()
            );

            return bid;
        });

        BidResponse response =
                biddingService
                        .placeBid(request);

        assertNotNull(response);

        assertEquals(
                100L,
                response.getId()
        );

        assertEquals(
                1L,
                response.getAuctionId()
        );

        assertEquals(
                10L,
                response.getBidderId()
        );

        assertEquals(
                new BigDecimal("1500"),
                response.getBidAmount()
        );

        verify(
                bidRepository
        ).save(any(Bid.class));
    }

    @Test
    void placeBidShouldRejectInvalidBid() {

        BidRequest request =
                new BidRequest();

        request.setAuctionId(1L);
        request.setBidderId(10L);

        request.setBidAmount(
                new BigDecimal("900")
        );

        when(
                auctionClientCircuitBreaker
                        .getAuctionById(1L)
        ).thenReturn(
                new AuctionResponse()
        );

        when(
                auctionClientCircuitBreaker
                        .validateBid(
                                1L,
                                new BigDecimal("900")
                        )
        ).thenReturn(false);

        assertThrows(
                InvalidBidException.class,
                () ->
                        biddingService
                                .placeBid(request)
        );

        verify(
                bidRepository,
                never()
        ).save(any(Bid.class));
    }

    @Test
    void placeBidShouldRejectMissingAuction() {

        BidRequest request =
                new BidRequest();

        request.setAuctionId(999L);
        request.setBidderId(10L);

        request.setBidAmount(
                new BigDecimal("1500")
        );

        when(
                auctionClientCircuitBreaker
                        .getAuctionById(999L)
        ).thenThrow(
                new RuntimeException(
                        "Auction unavailable"
                )
        );

        assertThrows(
                ResourceNotFoundException.class,
                () ->
                        biddingService
                                .placeBid(request)
        );

        verify(
                bidRepository,
                never()
        ).save(any(Bid.class));
    }

    @Test
    void getBidByIdSuccessfully() {

        Bid bid =
                new Bid();

        bid.setId(1L);
        bid.setAuctionId(2L);
        bid.setBidderId(10L);

        bid.setBidAmount(
                new BigDecimal("2000")
        );

        bid.setBidTime(
                LocalDateTime.now()
        );

        when(
                bidRepository.findById(1L)
        ).thenReturn(
                Optional.of(bid)
        );

        BidResponse response =
                biddingService
                        .getBidById(1L);

        assertEquals(
                1L,
                response.getId()
        );

        assertEquals(
                2L,
                response.getAuctionId()
        );

        assertEquals(
                10L,
                response.getBidderId()
        );
    }

    @Test
    void getHighestBidSuccessfully() {

        Bid bid =
                new Bid();

        bid.setId(5L);
        bid.setAuctionId(1L);
        bid.setBidderId(20L);

        bid.setBidAmount(
                new BigDecimal("5000")
        );

        bid.setBidTime(
                LocalDateTime.now()
        );

        when(
                bidRepository
                        .findTopByAuctionIdOrderByBidAmountDesc(
                                1L
                        )
        ).thenReturn(
                Optional.of(bid)
        );

        BidResponse response =
                biddingService
                        .getHighestBid(1L);

        assertEquals(
                new BigDecimal("5000"),
                response.getBidAmount()
        );

        assertEquals(
                20L,
                response.getBidderId()
        );
    }
}