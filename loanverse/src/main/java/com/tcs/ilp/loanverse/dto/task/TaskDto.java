
// dto/task/TaskDto.java
package com.tcs.ilp.loanverse.dto.task;

import java.time.OffsetDateTime;

public record TaskDto(
        Long id,
        String type,            // e.g., LOAN_TASK, FIELD_TASK
        String status,          // PENDING, IN_PROGRESS, REJECTED, COMPLETED
        Long assigneeUserId,
        Long loanApplicationId,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
