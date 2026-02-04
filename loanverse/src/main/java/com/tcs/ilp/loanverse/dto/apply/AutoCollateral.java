// src/main/java/com/tcs/ilp/loanverse/dto/apply/AutoCollateral.java
package com.tcs.ilp.loanverse.dto.apply;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class AutoCollateral {
    @NotNull @DecimalMin("0.01") private BigDecimal valuation;

    @NotNull @Pattern(regexp = "^(WHEELER_4|WHEELER_2)$") private String type;
    @NotBlank private String make;
    @NotBlank private String model;
    @NotNull @Min(1900) @Max(2100) private Integer purchase_year;
    @NotBlank private String ownership_document;
}