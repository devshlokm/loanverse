
// src/main/java/com/tcs/ilp/loanverse/dto/cust/ApplyLoanRequest.java
package com.tcs.ilp.loanverse.dto.cust;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
public class ApplyLoanRequest {
    @NotBlank
    private String stateJson; // must contain all required fields (validated in service)
}
