
// src/main/java/com/tcs/ilp/loanverse/dto/bank/FieldTaskResponseRequest.java
package com.tcs.ilp.loanverse.dto.bank;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class FieldTaskResponseRequest {
    @NotNull
    private Long taskId;
    @NotNull
    private String responseJson; // Mapping of documents etc.
}
