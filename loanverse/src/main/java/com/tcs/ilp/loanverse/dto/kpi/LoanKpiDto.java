package com.tcs.ilp.loanverse.dto.kpi;


import java.math.BigDecimal;

public record LoanKpiDto(
        long totalActiveLoans,
        BigDecimal totalDisbursed,
        BigDecimal outstandingPrincipal,
        long overdueCount,
        BigDecimal overdueAmount
) {}
