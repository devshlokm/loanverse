package com.tcs.ilp.loanverse.dto.auth;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class SignInSendOtpRequest {
    private String sessionId;
    @NotBlank private String captchaValue;
    @NotBlank private String username; // email or 10-digit phone
    @NotBlank private String password;
}

