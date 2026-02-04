
// src/main/java/com/tcs/ilp/loanverse/dto/bank/AssignFieldTaskRequest.java
package com.tcs.ilp.loanverse.dto.bank;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignFieldTaskRequest {
    @NotNull
    private Long taskId;
}
