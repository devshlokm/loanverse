
// src/main/java/com/tcs/ilp/loanverse/dto/cust/GetLoansResponse.java
package com.tcs.ilp.loanverse.dto.cust;

import com.tcs.ilp.loanverse.entity.enums.LoanStatusType;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class LoanSummary {
    private Long loanId;
    private BigDecimal totalOutstanding;
    private BigDecimal totalLimit;
    private Double currentInterestRate;
    private LoanStatusType status;
    private OffsetDateTime createdAt;
    private Double ltvRatio;
}
