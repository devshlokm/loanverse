package com.tcs.ilp.loanverse.dto.auth;


import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class SignInVerifyOtpRequest {
    private String sessionId;
    @NotBlank private String captchaValue;
    @NotBlank private String username;
    @NotBlank private String password;
    @NotBlank private String otp;
}
