
// src/main/java/com/tcs/ilp/loanverse/dto/bank/KpiResponses.java
package com.tcs.ilp.loanverse.dto.bank;

import lombok.*;
import java.math.BigDecimal;
import java.util.*;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class LoanKpiResponse {
    private Map<String, Long> countsByStatus;
    private BigDecimal totalOutstanding;
    private BigDecimal totalLimit;
}

