
// src/main/java/com/tcs/ilp/loanverse/dto/loan/AccountStatementDto.java
package com.tcs.ilp.loanverse.dto.loan;

import lombok.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AccountStatementDto {
    private Long transactionId;
    private BigDecimal amount;
    private String type;
    private String description;
    private OffsetDateTime timeStamp;
}
