package com.tcs.ilp.loanverse.dto.management;


import java.math.BigDecimal;

public record ManagementKpiDto(
        long applicationsReceived,
        long applicationsApproved,
        long applicationsRejected,
        long loansActive,
        BigDecimal portfolioValue,
        BigDecimal avgTicketSize
) {}
