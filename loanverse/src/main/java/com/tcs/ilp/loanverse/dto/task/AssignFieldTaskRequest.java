
// dto/task/AssignFieldTaskRequest.java
package com.tcs.ilp.loanverse.dto.task;

import jakarta.validation.constraints.NotNull;

public record AssignFieldTaskRequest(
        @NotNull Long taskId
) {}
