package com.tcs.ilp.loanverse.dto.auth;

import lombok.*;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class JwtLoginResponse {
    private String token;
    private String role;
}
