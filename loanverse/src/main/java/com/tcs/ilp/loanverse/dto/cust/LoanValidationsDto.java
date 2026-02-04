// src/main/java/com/tcs/ilp/loanverse/dto/cust/LoanValidationsDto.java
package com.tcs.ilp.loanverse.dto.cust;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class LoanValidationsDto {
    private Integer min_age_years;
    private Integer max_age_at_maturity_years;
    private BigDecimal min_loan_amount;
    private BigDecimal max_loan_amount;
    private Integer min_tenure_months;
    private Integer max_tenure_months;
    private Integer max_moratorium_months;
    private BigDecimal max_ltv_percent;
    private Boolean collateral_required;
}