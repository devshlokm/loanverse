
// src/main/java/com/tcs/ilp/loanverse/dto/loan/AccountStatementRequest.java
package com.tcs.ilp.loanverse.dto.loan;

import lombok.Data;

@Data
public class AccountStatementRequest {
    private Long loanId;
    // Expecting "from" and "to" as ISO date-time strings; Dates.parseOrNull will parse them
    private String from;
    private String to;
    // 1-based page index in this service (will be converted to 0-based)
    private Integer page = 1;
    private Integer size = 20;
}
