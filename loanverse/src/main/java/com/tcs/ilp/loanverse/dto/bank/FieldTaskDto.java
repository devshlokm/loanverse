// src/main/java/com/tcs/ilp/loanverse/dto/bank/FieldTaskResponseDto.java
package com.tcs.ilp.loanverse.dto.bank;

import com.tcs.ilp.loanverse.entity.LoanApplicationDetail;
import lombok.*;


@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FieldTaskDto {
    private Long taskId;
    private LoanApplicationDetail loanApplicationDetail;
//    private Map<String, String> fieldOfficerChecklist; // merged, partially filled
    private String message; // optional
}
