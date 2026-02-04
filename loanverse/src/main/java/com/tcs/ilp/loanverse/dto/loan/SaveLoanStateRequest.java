
// dto/loan/SaveLoanStateRequest.java
package com.tcs.ilp.loanverse.dto.loan;

import com.tcs.ilp.loanverse.entity.enums.LoanType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.Map;

@Data
public class SaveLoanStateRequest {
    @NotNull private LoanType loanType;
    @NotNull private Map<String, Object> state;
    private Long loanApplicationId; // optional: if absent -> create new in 'incomplete'
}
