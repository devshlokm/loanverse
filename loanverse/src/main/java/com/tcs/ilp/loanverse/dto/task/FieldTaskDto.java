
// dto/task/FieldTaskDto.java
package com.tcs.ilp.loanverse.dto.task;

import java.time.OffsetDateTime;
import java.util.Map;

public record FieldTaskDto(
        Long id,
        Long parentTaskId,
        Long loanApplicationId,
        Long fieldOfficerUserId,
        String status,
        String notes,
        Map<String, Object> extra, // e.g., checklist, geo, images metadata
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
