
// src/main/java/com/tcs/ilp/loanverse/dto/bank/LoanFilterRequest.java
package com.tcs.ilp.loanverse.dto.bank;
import com.tcs.ilp.loanverse.entity.enums.LoanStatusType;
import lombok.Data;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
public class LoanFilterRequest {
    private Long userId;
    private Long branchId;
    private LoanStatusType status;
    private OffsetDateTime from;
    private OffsetDateTime to;
    private BigDecimal minOutstanding;
    private BigDecimal maxOutstanding;
    private Double ltvMin;
    private Double ltvMax;
    private Integer page = 0;
    private Integer size = 20;
    private String sort = "createdAt,desc";
}
