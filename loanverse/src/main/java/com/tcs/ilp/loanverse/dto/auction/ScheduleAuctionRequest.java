
// src/main/java/com/tcs/ilp/loanverse/dto/auction/ScheduleAuctionRequest.java
package com.tcs.ilp.loanverse.dto.auction;

import com.tcs.ilp.loanverse.entity.enums.AuctionStatus;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
public class ScheduleAuctionRequest {
    @NotNull private Long collateralId;
    @NotNull @Digits(integer=19,fraction=2) private BigDecimal minBidValue;
    @NotNull private OffsetDateTime startingTime;
    @NotNull private OffsetDateTime endingTime;
    @NotNull private AuctionStatus status; // scheduled by default
}
