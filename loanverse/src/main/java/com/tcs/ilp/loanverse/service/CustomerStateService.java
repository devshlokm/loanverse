// src/main/java/com/tcs/ilp/loanverse/service/CustomerStateService.java
package com.tcs.ilp.loanverse.service;

import com.tcs.ilp.loanverse.dto.cust.LatestStateResponse;
import com.tcs.ilp.loanverse.entity.LoanApplication;
import com.tcs.ilp.loanverse.entity.enums.LoanApplicationStatus;
import com.tcs.ilp.loanverse.exception.ApiException;
import com.tcs.ilp.loanverse.exception.ErrorCode;
import com.tcs.ilp.loanverse.repo.LoanApplicationRepository;
import com.tcs.ilp.loanverse.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerStateService {

    private final LoanApplicationRepository loanApplicationRepo;

    @Transactional(readOnly = true)
    public LatestStateResponse getLatestIncompleteStateForCurrentUser() {
        Long uid = SecurityUtils.currentUserIdOrThrow();

        LoanApplication la = loanApplicationRepo
                .findTopByUser_UserIdAndStatusOrderByCreatedAtDesc(uid, LoanApplicationStatus.incomplete)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "No incomplete loan application found"));

        return LatestStateResponse.builder()
                .loanApplicationId(la.getLoanApplicationId())
                .status(la.getStatus())
                .stateJson(la.getState())
                .createdAt(la.getCreatedAt())
                .updatedAt(la.getUpdatedAt())
                .build();
    }
}