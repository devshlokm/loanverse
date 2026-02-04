
// dto/loan/ApplyLoanRequest.java
package com.tcs.ilp.loanverse.dto.loan;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ApplyLoanRequest {
    @NotNull private Long loanApplicationId;
    @NotNull private Boolean confirm;
}
