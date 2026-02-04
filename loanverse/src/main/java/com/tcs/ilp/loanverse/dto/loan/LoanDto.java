package com.tcs.ilp.loanverse.dto.loan;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LoanDto(
        Long id,
        String productCode,
        String status,
        BigDecimal principal,
        BigDecimal interestRateAnnual,
        LocalDate startDate,
        LocalDate endDate,
        Long customerId,
        Long branchId
) {}
