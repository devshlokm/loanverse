
// dto/loan/RepaymentHealthDataRequest.java
package com.tcs.ilp.loanverse.dto.loan;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
public class RepaymentHealthDataRequest {
    @Data
    public static class Filters {
        private Long branchId;     // optional
        private String status;     // optional: "normal" | "npa" | etc.
    }
    @NotNull private Filters filters;
    @NotNull private Integer page;
    @NotNull private Integer size;
}
