
// dto/task/LoanApplicationResponseRequest.java
package com.tcs.ilp.loanverse.dto.task;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record LoanApplicationResponseRequest(
        @NotNull Long taskId,
        @NotNull @Pattern(regexp = "APPROVE|REJECT") String response,
        String notes
) {}
