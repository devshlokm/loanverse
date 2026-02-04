package com.tcs.ilp.loanverse.dto.loan;


import java.time.LocalDate;
import java.util.Set;

public record LoanFilter(
        Set<String> statuses,
        Set<String> productCodes,
        Long branchId,
        Long customerId,
        LocalDate fromDate,
        LocalDate toDate,
        Integer page,
        Integer size
) {}
