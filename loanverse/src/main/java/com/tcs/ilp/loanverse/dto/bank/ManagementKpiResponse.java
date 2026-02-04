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
public class ManagementKpiResponse {
    private Map<String, Long> applicationCountsByStatus;
    private Map<String, Long> loanCountsByStatus;
    private BigDecimal totalOutstanding;
    private BigDecimal totalLimit;
}
