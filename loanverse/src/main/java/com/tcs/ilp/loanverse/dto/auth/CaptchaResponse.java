package com.tcs.ilp.loanverse.dto.auth;


import lombok.*;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class CaptchaResponse {
    private String captchaId;
    private String imageBase64;
}

