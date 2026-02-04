package com.tcs.ilp.loanverse.dto.task;


import com.tcs.ilp.loanverse.dto.loan.LoanDto;
import java.util.List;
import java.util.Map;

public record LoanTaskDetailsDto(
        Long taskId,
        LoanDto loan,
        Map<String, Object> loanApplicationDetails,
        List<Map<String, Object>> incomeDetails,
        List<Map<String, Object>> collateralDetails,
        List<Map<String, Object>> files
) {}
