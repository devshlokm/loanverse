
// src/main/java/com/tcs/ilp/loanverse/dto/cust/AccountStatementRequest.java
package com.tcs.ilp.loanverse.dto.cust;

import lombok.Data;

import java.time.OffsetDateTime;

@Data
public class AccountStatementRequest {
    private Long loanId;
    private OffsetDateTime start;
    private OffsetDateTime end;
    private Integer page = 0;
    private Integer size = 20;
}
