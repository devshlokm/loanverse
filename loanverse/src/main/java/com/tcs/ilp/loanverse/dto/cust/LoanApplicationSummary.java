
// src/main/java/com/tcs/ilp/loanverse/dto/cust/GetLoanApplicationsResponse.java
package com.tcs.ilp.loanverse.dto.cust;

import com.tcs.ilp.loanverse.entity.enums.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class LoanApplicationSummary {
    private Long loanApplicationId;
    private LoanApplicationStatus status;
    private String state; // raw JSON (string)
    private OffsetDateTime createdAt;

    // Some detail fields
    private LoanType loanType;
    private BigDecimal loanAmount;
    private Integer loanTenure;
}
