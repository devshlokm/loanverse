package com.tcs.ilp.loanverse.dto.auth;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ForgotPwdVerifyOtpRequest {
    private String sessionId;
    @NotBlank private String captchaValue;
    @NotBlank private String username;
    @NotBlank @Size(min=8) private String password;
    @NotBlank private String otp;
}
