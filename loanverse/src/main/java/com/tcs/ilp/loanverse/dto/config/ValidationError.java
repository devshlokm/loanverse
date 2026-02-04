// src/main/java/com/tcs/ilp/loanverse/dto/config/ValidationError.java
package com.tcs.ilp.loanverse.dto.config;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ValidationError {
    private String code;   // e.g., "min_age_violation"
    private Object value;  // actual input
    private Object limit;  // rule boundary
}