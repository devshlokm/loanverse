
// src/main/java/com/tcs/ilp/loanverse/dto/bank/LoanKpiRequest.java
package com.tcs.ilp.loanverse.dto.bank;
import lombok.Data;
import java.time.OffsetDateTime;

@Data
public class LoanKpiRequest {
    private Long branchId;
    private OffsetDateTime from;
    private OffsetDateTime to;
}
