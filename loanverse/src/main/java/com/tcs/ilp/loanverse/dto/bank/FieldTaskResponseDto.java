// src/main/java/com/tcs/ilp/loanverse/dto/bank/FieldTaskResponseDto.java
package com.tcs.ilp.loanverse.dto.bank;


import com.tcs.ilp.loanverse.entity.CustomerProfile;

import lombok.*;
import java.util.Map;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FieldTaskResponseDto {
    private Long taskId;
    private Long loanApplicationId;
    private Map<String, String> fieldOfficerChecklist; // merged, partially filled
    private String message; // optional
    private CustomerProfile user;
}
