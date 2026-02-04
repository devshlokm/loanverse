// src/main/java/com/tcs/ilp/loanverse/dto/apply/JewelleryCollateral.java
package com.tcs.ilp.loanverse.dto.apply;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class JewelleryCollateral {
    @NotNull @DecimalMin("0.01") private BigDecimal valuation;

    @NotNull @Pattern(regexp = "^(gold|silver)$") private String type;
    @NotNull @DecimalMin("0.01") private Double weight;
    @NotNull @DecimalMin("0.01") private Double purity;
    @NotBlank private String documents;
}