package com.tcs.ilp.loanverse.dto.auth;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;

@Data
public class RegisterSendOtpRequest {
    private String sessionId;
    @NotBlank private String captchaValue;

    @NotNull private UserDto user;
    @NotNull private CustomerProfileDto customerProfile;

    @Data
    public static class UserDto {
        @NotBlank private String firstName;
        private String middleName;
        @NotBlank private String lastName;
        @Email @NotBlank private String email;
        @Pattern(regexp="^[0-9]{10}$") @NotBlank private String phone;
        @NotBlank @Size(min=8) private String password;
    }
    @Data
    public static class CustomerProfileDto {
        @NotNull private LocalDate dateOfBirth;
        @Pattern(regexp="^[A-Z]{5}[0-9]{4}[A-Z]$") @NotBlank private String pan;
        @Pattern(regexp="^[0-9]{12}$") @NotBlank private String aadhar;
        @NotNull private AddressDto address;
    }
    @Data
    public static class AddressDto {
        @NotBlank private String addressLine1;
        private String addressLine2;
        @Pattern(regexp="^[0-9]{6}$") @NotBlank private String pincode;
        @NotBlank private String city;
        @NotBlank private String state;
    }
}

