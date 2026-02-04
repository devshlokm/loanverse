
// src/main/java/com/tcs/ilp/loanverse/dto/cust/KfsResponseRequest.java
package com.tcs.ilp.loanverse.dto.cust;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class KfsResponseRequest {
    @NotNull
    private Boolean accepted;
}
