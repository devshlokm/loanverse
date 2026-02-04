
// src/main/java/com/tcs/ilp/loanverse/dto/cust/LoanDetailsDto.java
package com.tcs.ilp.loanverse.dto.cust;

import com.tcs.ilp.loanverse.entity.enums.LoanStatusType;
import lombok.*;

import java.math.BigDecimal;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class LoanDetailsDto {
    private Long loanId;
    private BigDecimal totalOutstanding;
    private BigDecimal totalLimit;
    private Double currentInterestRate;
    private LoanStatusType status;
    private BigDecimal monthlyEmi;
    private BigDecimal totalCredits;
    private BigDecimal totalDebits;
}
