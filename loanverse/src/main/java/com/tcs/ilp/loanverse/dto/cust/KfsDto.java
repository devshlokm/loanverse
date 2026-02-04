
// src/main/java/com/tcs/ilp/loanverse/dto/cust/KfsDto.java
package com.tcs.ilp.loanverse.dto.cust;

import lombok.*;

import java.math.BigDecimal;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class KfsDto {
    private Long loanApplicationId;
    private BigDecimal loanAmount;
    private Integer loanTenure;
    private Double loanInterestRate;
    private String repaymentSchedule; // jsonb string
    private BigDecimal monthlyEmi;
}
