package com.tcs.ilp.loanverse.dto.bank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

/** DTO for GET /bank/get-auction-data and GET /bank/get-auction-id (avoids entity/lazy serialization). */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuctionListItemDto {
    private Long auctionId;
    private Long collateralId;
    private String collateralType;
    private BigDecimal valuation;
    private String status;
    private BigDecimal minBidValue;
    private OffsetDateTime startingTime;
    private OffsetDateTime endingTime;
    private OffsetDateTime createdAt;
}
