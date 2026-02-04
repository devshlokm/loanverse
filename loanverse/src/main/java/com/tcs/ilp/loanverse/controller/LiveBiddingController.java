package com.tcs.ilp.loanverse.controller;

import com.tcs.ilp.loanverse.dto.ApiResponse;
import com.tcs.ilp.loanverse.dto.auction.LiveBiddingStatusDto;
import com.tcs.ilp.loanverse.dto.auction.PlaceBidRequest;
import com.tcs.ilp.loanverse.service.AuctionService;
import com.tcs.ilp.loanverse.service.LiveBiddingBroadcaster;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import jakarta.validation.Valid;
import java.math.BigDecimal;

/**
 * Stateless live bidding: validates application approved and auction live (status from batches),
 * places bid only if higher than current highest and updates auction table; broadcasts highest bid via SSE.
 */
@RestController
@RequiredArgsConstructor
public class LiveBiddingController {

    private final AuctionService auctionService;
    private final LiveBiddingBroadcaster liveBiddingBroadcaster;

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/cust/live-bidding/{auctionId}")
    public ApiResponse<LiveBiddingStatusDto> getLiveStatus(@PathVariable("auctionId") Long auctionId) {
        return ApiResponse.ok(auctionService.getLiveBiddingStatus(auctionId), "");
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/cust/live-bidding/{auctionId}/bid")
    public ApiResponse<BigDecimal> placeBid(
            @PathVariable("auctionId") Long auctionId,
            @Valid @RequestBody PlaceBidRequest req) {
        if (!auctionId.equals(req.getAuctionId())) {
            req.setAuctionId(auctionId);
        }
        BigDecimal newHighest = auctionService.placeBidLive(auctionId, req.getBidAmt());
        return ApiResponse.ok(newHighest, "Bid placed; you are the current highest.");
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping(value = "/cust/live-bidding/{auctionId}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamHighestBid(@PathVariable("auctionId") Long auctionId) {
        SseEmitter emitter = liveBiddingBroadcaster.subscribe(auctionId);
        LiveBiddingStatusDto status = auctionService.getLiveBiddingStatus(auctionId);
        if (status.getCurrentHighestBid() != null) {
            try {
                emitter.send(SseEmitter.event().name("highestBid").data(status.getCurrentHighestBid().toPlainString()));
            } catch (Exception ignored) { }
        }
        return emitter;
    }
}
