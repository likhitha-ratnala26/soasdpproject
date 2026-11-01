package com.klef.ms.sdp.service;

import com.klef.ms.sdp.client.PaymentClientCircuitBreaker;
import com.klef.ms.sdp.dto.AuctionRequest;
import com.klef.ms.sdp.dto.AuctionResponse;
import com.klef.ms.sdp.dto.PaymentRequest;
import com.klef.ms.sdp.dto.WinnerResponse;
import com.klef.ms.sdp.entity.Auction;
import com.klef.ms.sdp.repository.AuctionRepository;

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
class AuctionServiceImplTest {

    @Mock
    private AuctionRepository auctionRepository;

    @Mock
    private PaymentClientCircuitBreaker paymentClientCircuitBreaker;

    private AuctionServiceImpl auctionService;

    @BeforeEach
    void setUp() {

        auctionService =
                new AuctionServiceImpl(
                        auctionRepository,
                        paymentClientCircuitBreaker
                );
    }

    @Test
    void createAuctionSuccessfully() {

        AuctionRequest request =
                new AuctionRequest();

        request.setTitle("Laptop Auction");
        request.setDescription("Gaming laptop");
        request.setStartingBid(
                new BigDecimal("1000.00")
        );

        request.setStartTime(
                LocalDateTime.now()
                        .plusMinutes(5)
        );

        request.setEndTime(
                LocalDateTime.now()
                        .plusHours(1)
        );

        when(
                auctionRepository.save(
                        any(Auction.class)
                )
        ).thenAnswer(invocation -> {

            Auction auction =
                    invocation.getArgument(0);

            auction.setId(1L);

            return auction;
        });

        AuctionResponse response =
                auctionService
                        .createAuction(request);

        assertNotNull(response);

        assertEquals(
                1L,
                response.getId()
        );

        assertEquals(
                "Laptop Auction",
                response.getTitle()
        );

        assertEquals(
                "CREATED",
                response.getStatus()
        );

        assertEquals(
                new BigDecimal("1000.00"),
                response.getCurrentBid()
        );

        assertNull(
                response.getHighestBidderId()
        );

        assertNull(
                response.getWinnerId()
        );
    }

    @Test
    void createAuctionShouldRejectInvalidEndTime() {

        AuctionRequest request =
                new AuctionRequest();

        request.setTitle("Laptop");
        request.setDescription("Test");

        request.setStartingBid(
                new BigDecimal("1000")
        );

        request.setStartTime(
                LocalDateTime.now()
                        .plusHours(2)
        );

        request.setEndTime(
                LocalDateTime.now()
                        .plusHours(1)
        );

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () ->
                                auctionService
                                        .createAuction(
                                                request
                                        )
                );

        assertEquals(
                "End time must be after start time",
                exception.getMessage()
        );

        verify(
                auctionRepository,
                never()
        ).save(any(Auction.class));
    }

    @Test
    void startAuctionSuccessfully() {

        Auction auction =
                new Auction();

        auction.setId(1L);
        auction.setTitle("Laptop");
        auction.setDescription("Auction");

        auction.setStartingBid(
                new BigDecimal("1000")
        );

        auction.setCurrentBid(
                new BigDecimal("1000")
        );

        auction.setStatus("CREATED");

        auction.setStartTime(
                LocalDateTime.now()
                        .minusSeconds(10)
        );

        auction.setEndTime(
                LocalDateTime.now()
                        .plusMinutes(30)
        );

        when(
                auctionRepository.findById(1L)
        ).thenReturn(
                Optional.of(auction)
        );

        when(
                auctionRepository.save(auction)
        ).thenReturn(auction);

        AuctionResponse response =
                auctionService
                        .startAuction(1L);

        assertEquals(
                "ACTIVE",
                response.getStatus()
        );
    }

    @Test
    void validateBidShouldAcceptHigherBid() {

        Auction auction =
                new Auction();

        auction.setId(1L);
        auction.setStatus("ACTIVE");

        auction.setCurrentBid(
                new BigDecimal("1000")
        );

        auction.setEndTime(
                LocalDateTime.now()
                        .plusMinutes(10)
        );

        when(
                auctionRepository.findById(1L)
        ).thenReturn(
                Optional.of(auction)
        );

        boolean valid =
                auctionService.validateBid(
                        1L,
                        new BigDecimal("1200")
                );

        assertTrue(valid);
    }

    @Test
    void validateBidShouldRejectLowerBid() {

        Auction auction =
                new Auction();

        auction.setId(1L);
        auction.setStatus("ACTIVE");

        auction.setCurrentBid(
                new BigDecimal("1000")
        );

        auction.setEndTime(
                LocalDateTime.now()
                        .plusMinutes(10)
        );

        when(
                auctionRepository.findById(1L)
        ).thenReturn(
                Optional.of(auction)
        );

        boolean valid =
                auctionService.validateBid(
                        1L,
                        new BigDecimal("900")
                );

        assertFalse(valid);
    }

    @Test
    void updateHighestBidShouldUseAtomicUpdate() {

        when(
                auctionRepository
                        .updateHighestBidAtomically(
                                1L,
                                10L,
                                new BigDecimal("1500")
                        )
        ).thenReturn(1);

        assertDoesNotThrow(() ->
                auctionService
                        .updateHighestBid(
                                1L,
                                10L,
                                new BigDecimal("1500")
                        )
        );

        verify(
                auctionRepository
        ).updateHighestBidAtomically(
                1L,
                10L,
                new BigDecimal("1500")
        );
    }

    @Test
    void closeAuctionShouldRejectEarlyClosing() {

        Auction auction =
                new Auction();

        auction.setId(1L);
        auction.setStatus("ACTIVE");

        auction.setEndTime(
                LocalDateTime.now()
                        .plusMinutes(30)
        );

        when(
                auctionRepository.findById(1L)
        ).thenReturn(
                Optional.of(auction)
        );

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () ->
                                auctionService
                                        .closeAuction(1L)
                );

        assertEquals(
                "Auction cannot be closed before its scheduled end time",
                exception.getMessage()
        );
    }

    @Test
    void closeAuctionShouldFinalizeWinner() {

        Auction auction =
                new Auction();

        auction.setId(1L);
        auction.setTitle("Laptop");
        auction.setDescription("Auction");

        auction.setStartingBid(
                new BigDecimal("1000")
        );

        auction.setCurrentBid(
                new BigDecimal("1800")
        );

        auction.setHighestBidderId(
                25L
        );

        auction.setStatus("ACTIVE");

        auction.setStartTime(
                LocalDateTime.now()
                        .minusHours(1)
        );

        auction.setEndTime(
                LocalDateTime.now()
                        .minusSeconds(5)
        );

        when(
                auctionRepository.findById(1L)
        ).thenReturn(
                Optional.of(auction)
        );

        when(
                auctionRepository.save(auction)
        ).thenReturn(auction);

        WinnerResponse response =
                auctionService
                        .closeAuction(1L);

        assertEquals(
                "CLOSED",
                response.getStatus()
        );

        assertEquals(
                25L,
                response.getWinnerId()
        );

        assertEquals(
                new BigDecimal("1800"),
                response.getWinningBid()
        );

        verify(
                paymentClientCircuitBreaker
        ).createPayment(
                any(PaymentRequest.class)
        );
    }
}