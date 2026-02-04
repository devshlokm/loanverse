// src/main/java/com/tcs/ilp/loanverse/dto/cust/GetValidationsResponse.java
package com.tcs.ilp.loanverse.dto.cust;

import lombok.Data;

@Data
public class GetValidationsResponse {
    private String loanType;
    private LoanValidationsDto validations;
}