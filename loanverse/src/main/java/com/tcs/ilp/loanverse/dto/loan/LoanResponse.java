
// src/main/java/com/tcs/ilp/loanverse/dto/loan/LoanResponse.java
package com.tcs.ilp.loanverse.dto.loan;

import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class LoanResponse {
    private Long loanId;
    private Double currentInterestRate;
    private BigDecimal totalOutstanding;
    private BigDecimal totalLimit;
    private String status;
    private Long branchId;
    private OffsetDateTime createdAt;
    private Double ltvRatio;
    private BigDecimal totalCredits;
    private BigDecimal totalDebits;
    private BigDecimal monthlyEmi;
    private List<Txn> statements;

    @Data @AllArgsConstructor @NoArgsConstructor @Builder
    public static class Txn {
        private Long transactionId;
        private String type;
        private BigDecimal amount;
        private String description;
        private OffsetDateTime timeStamp;
    }
}
