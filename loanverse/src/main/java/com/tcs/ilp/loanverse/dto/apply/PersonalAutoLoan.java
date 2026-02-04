// src/main/java/com/tcs/ilp/loanverse/dto/apply/PersonalAutoLoan.java
package com.tcs.ilp.loanverse.dto.apply;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PersonalAutoLoan extends BaseLoanSpec {
    @Valid @NotNull private AutoCollateral collateral;
}