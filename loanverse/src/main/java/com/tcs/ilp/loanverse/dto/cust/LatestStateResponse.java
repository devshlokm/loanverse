// src/main/java/com/tcs/ilp/loanverse/dto/cust/LatestStateResponse.java
package com.tcs.ilp.loanverse.dto.cust;

import com.tcs.ilp.loanverse.entity.enums.LoanApplicationStatus;
import lombok.*;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LatestStateResponse {
    private Long loanApplicationId;
    private LoanApplicationStatus status;
    private String stateJson;
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
}