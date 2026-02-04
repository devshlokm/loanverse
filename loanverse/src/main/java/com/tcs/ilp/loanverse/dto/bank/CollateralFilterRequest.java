
// src/main/java/com/tcs/ilp/loanverse/dto/bank/CollateralFilterRequest.java
package com.tcs.ilp.loanverse.dto.bank;
import com.tcs.ilp.loanverse.entity.enums.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Data
public class CollateralFilterRequest {
    private CollateralStatus status;
    private CollateralType type;
    private Long branchId;
    private BigDecimal minValuation;
    private BigDecimal maxValuation;
    private OffsetDateTime from;
    private OffsetDateTime to;
    private double ltv;
    private Boolean hasLoan;
    private Integer page = 0;
    private Integer size = 20;
    private String sort = "createdAt,desc";
}
