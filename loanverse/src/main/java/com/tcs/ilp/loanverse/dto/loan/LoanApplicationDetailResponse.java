
// dto/loan/LoanApplicationDetailResponse.java
package com.tcs.ilp.loanverse.dto.loan;

import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class LoanApplicationDetailResponse {
    private Long loanApplicationId;
    private String status;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    private String loanType;
    private BigDecimal loanAmount;
    private Integer loanTenure;
    private Boolean termsAndCondition;
    private Integer moratoriumMonths;
    private Long taskId;
    private Long loanId;
    private String rejectReason;

    private Map<String,Object> state;
    private Map<String,Object> fieldCheckList;
    private Map<String,Object> loanOfficerCheckList;
}
