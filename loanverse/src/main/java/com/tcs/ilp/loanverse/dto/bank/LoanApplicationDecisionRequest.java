
// src/main/java/com/tcs/ilp/loanverse/dto/bank/LoanApplicationDecisionRequest.java
package com.tcs.ilp.loanverse.dto.bank;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LoanApplicationDecisionRequest {
    @NotNull
    private Long taskId;
    @NotNull
    private Boolean approve;
    private Integer cibilScore;
    private String rejectReason;
    private String loanChecklist;
}
