// src/main/java/com/tcs/ilp/loanverse/dto/apply/AutoLoan.java
package com.tcs.ilp.loanverse.dto.apply;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AutoLoan extends BaseLoanSpec {
    @Valid @NotNull private AutoCollateral collateral;
}
