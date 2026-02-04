
// src/main/java/com/tcs/ilp/loanverse/dto/bank/RepaymentHealthFilterRequest.java
package com.tcs.ilp.loanverse.dto.bank;
import com.tcs.ilp.loanverse.entity.enums.LoanStatusType;
import lombok.Data;
import java.time.OffsetDateTime;

@Data
public class RepaymentHealthFilterRequest {
    private Long branchId;
    private LoanStatusType status; // e.g., _1_month_delay, _2_month_delay, npa
    private OffsetDateTime from;
    private OffsetDateTime to;
    private Integer page = 0;
    private Integer size = 20;
}
