
// dto/loan/KfsResponseDto.java
package com.tcs.ilp.loanverse.dto.loan;

import lombok.*;
import java.math.BigDecimal;
import java.util.Map;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class KfsResponseDto {
    private Long loanApplicationId;
    private BigDecimal loanAmount;
    private Integer loanTenure;
    private Double loanInterestRate;
    private BigDecimal monthlyEmi;
    private Map<String,Object> repaymentSchedule;
}
