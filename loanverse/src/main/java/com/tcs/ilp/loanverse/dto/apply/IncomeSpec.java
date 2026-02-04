// src/main/java/com/tcs/ilp/loanverse/dto/apply/IncomeSpec.java
package com.tcs.ilp.loanverse.dto.apply;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class IncomeSpec {
    @NotNull @Pattern(regexp = "^(salaried|self_employed)$")
    private String employmentType;

    @NotBlank private String companyName;
    @NotNull @DecimalMin("0.01") private BigDecimal grossAnnualIncome;
    @NotBlank private String designation;

    @NotBlank @Pattern(regexp = "^[0-9]{9,20}$") private String accountNo;
    @Pattern(regexp = "^[A-Z]{4}0[0-9A-Z]{6}$") private String ifsc;
    @Pattern(regexp = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$")
    private String gstNumber;

    private String itrProof;
    private String paySlip;
    private String bankStatement;
}