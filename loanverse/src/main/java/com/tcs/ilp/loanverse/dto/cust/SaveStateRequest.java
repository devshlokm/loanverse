
// src/main/java/com/tcs/ilp/loanverse/dto/cust/SaveStateRequest.java
package com.tcs.ilp.loanverse.dto.cust;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
public class SaveStateRequest {
    private Long loanApplicationId; // optional
   @NotBlank private String loanType;
    @NotBlank
    private String stateJson; // JSON string
}
