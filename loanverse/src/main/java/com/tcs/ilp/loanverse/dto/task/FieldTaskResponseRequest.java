
// dto/task/FieldTaskResponseRequest.java
package com.tcs.ilp.loanverse.dto.task;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public record FieldTaskResponseRequest(
        @NotNull Long taskId,
        String notes,
        @NotNull List<DocumentMappingItem> mappings
) {
    // Maps uploaded field documents to loan document placeholders/requirements
    public static record DocumentMappingItem(
            @NotNull Long uploadedDocumentId,
            @NotNull String targetKey  // e.g., "ADDRESS_PROOF", "INCOME_STATEMENT"
    ) {}
}
