// src/main/java/com/tcs/ilp/loanverse/dto/apply/HomeLoan.java
package com.tcs.ilp.loanverse.dto.apply;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class HomeLoan extends BaseLoanSpec {
    @Valid @NotNull private PropertyCollateral collateral;
}