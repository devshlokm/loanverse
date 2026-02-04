package com.tcs.ilp.loanverse.dto.auction;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PlaceBidRequest {
    @NotNull
    private Long auctionId;
    @NotNull
    @DecimalMin(value = "0.01", message = "Bid amount must be positive")
    private BigDecimal bidAmt;
}
