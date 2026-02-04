// src/main/java/com/tcs/ilp/loanverse/dto/apply/PersonalSecuritiesLoan.java
package com.tcs.ilp.loanverse.dto.apply;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PersonalSecuritiesLoan extends BaseLoanSpec {
    @Valid @NotNull private SecuritiesCollateral collateral;
}