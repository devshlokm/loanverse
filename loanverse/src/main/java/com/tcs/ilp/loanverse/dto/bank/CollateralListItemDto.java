package com.tcs.ilp.loanverse.dto.bank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** DTO for GET /bank/get-auction-elligible-collaterals (avoids entity/lazy serialization). */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CollateralListItemDto {
    private Long collateralId;
    private String collateralType;
    private BigDecimal valuation;
    private String status;
}
