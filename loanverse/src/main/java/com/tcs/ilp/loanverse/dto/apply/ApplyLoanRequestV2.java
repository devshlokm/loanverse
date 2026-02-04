// src/main/java/com/tcs/ilp/loanverse/dto/apply/ApplyLoanRequestV2.java
package com.tcs.ilp.loanverse.dto.apply;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ApplyLoanRequestV2 {

    /** Optional: reuse an existing application; if null, service reuses latest 'incomplete' else creates new. */
    private Long loanApplicationId;

    /** Polymorphic loan spec (discriminator: loanType) */
    @Valid @NotNull
    private LoanSpec loan;

    /** Income details for underwriting */
    @Valid @NotNull
    private IncomeSpec income;

    /** Optional employer/business address */
    @Valid
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private EmployerAddressSpec employerAddress;

    /** Optional simple doc references */
    @Valid
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private DocumentSpec documents;

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class DocumentSpec {
        private String addressProof;
        private String idProof;
    }
}