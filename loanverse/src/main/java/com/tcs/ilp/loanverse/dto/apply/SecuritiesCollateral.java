// src/main/java/com/tcs/ilp/loanverse/dto/apply/SecuritiesCollateral.java
package com.tcs.ilp.loanverse.dto.apply;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class SecuritiesCollateral {
    @NotNull @DecimalMin("0.01") private BigDecimal valuation;

    @NotNull @Pattern(regexp = "^(share|bond|MF)$") private String type;
    @NotBlank @Pattern(regexp = "^[A-Z0-9]{12}$") private String isin;
    @NotNull @DecimalMin("0.01") private Double quantity;
    @NotBlank private String demat_account_number;
    @NotBlank private String ownership_documents;
}