package com.tcs.ilp.loanverse.dto.bank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Map;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CollateralKpiResponse {
    private Map<String, Long> countsByType;
    private Map<String, Long> countsByStatus;
    private BigDecimal totalValuation;
}
