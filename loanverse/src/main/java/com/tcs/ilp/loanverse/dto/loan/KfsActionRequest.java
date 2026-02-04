
// dto/loan/KfsActionRequest.java
package com.tcs.ilp.loanverse.dto.loan;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class KfsActionRequest {
    /** "accept" | "decline" */
    @NotBlank private String response;
}
