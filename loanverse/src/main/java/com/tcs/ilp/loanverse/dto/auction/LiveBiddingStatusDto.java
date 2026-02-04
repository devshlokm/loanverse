package com.tcs.ilp.loanverse.dto.auction;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LiveBiddingStatusDto {
    private Long auctionId;
    private String status;           // scheduled | live | completed | canceled
    private BigDecimal minBidValue;
    private BigDecimal currentHighestBid; // null if no bids yet
    private OffsetDateTime endingTime;
    private boolean applicationApproved; // current user has approved application for this auction
    private boolean canBid;              // applicationApproved && status == live
}
