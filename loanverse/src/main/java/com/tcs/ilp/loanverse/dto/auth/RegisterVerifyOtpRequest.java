package com.tcs.ilp.loanverse.dto.auth;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class RegisterVerifyOtpRequest {
    private String sessionId;
    @NotBlank private String captchaValue;

    // Full registration details again
    @NotNull private RegisterSendOtpRequest.UserDto user;
    @NotNull private RegisterSendOtpRequest.CustomerProfileDto customerProfile;

    @NotBlank private String emailOtp;
    @NotBlank private String phoneOtp;
}
