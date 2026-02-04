// src/main/java/com/tcs/ilp/loanverse/dto/config/ValidationResult.java
package com.tcs.ilp.loanverse.dto.config;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ValidationResult {
    @Builder.Default
    private boolean valid = true;

    @Builder.Default
    private List<ValidationError> errors = new ArrayList<>();

    public void add(String code, Object value, Object limit) {
        this.valid = false;
        this.errors.add(ValidationError.builder()
                .code(code)
                .value(value)
                .limit(limit)
                .build());
    }
}