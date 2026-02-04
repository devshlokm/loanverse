package com.tcs.ilp.loanverse.dto;

import lombok.*;

@Data @AllArgsConstructor @NoArgsConstructor
public class ErrorResponse {
    private String code;
    private String message;


}
