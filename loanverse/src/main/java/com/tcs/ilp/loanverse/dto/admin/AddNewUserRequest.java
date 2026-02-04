//
//package com.tcs.ilp.loanverse.dto.admin;
//
//import jakarta.validation.constraints.*;
//import lombok.*;
//import java.time.LocalDate;
//
//@Data
//public class AddNewUserRequest {
////    @NotBlank private String token; // JWT
//    @NotNull  private UserDto user;
//    private CustomerProfileDto customerProfile; // optional
//
//    @Data
//    public static class UserDto {
//        @NotBlank private String firstName;
//        private String middleName;
//        @NotBlank private String lastName;
//        @Email @NotBlank private String email;
//        @Pattern(regexp = "^[0-9]{10}$") @NotBlank private String phone;
//        @NotBlank @Size(min = 8) private String password;
//        @NotBlank private String role;    // user_role enum string
//        private Boolean status;           // default true if null
//    }
//
//    @Data
//    public static class CustomerProfileDto {
//        @NotNull private LocalDate dateOfBirth;
//        @Pattern(regexp="^[A-Z]{5}[0-9]{4}[A-Z]$") @NotBlank private String pan;
//        @Pattern(regexp="^[0-9]{12}$") @NotBlank private String aadhar;
//        @NotNull private AddressDto address;
//    }
//
//    @Data
//    public static class AddressDto {
//        @NotBlank private String addressLine1;
//        private String addressLine2;
//        @Pattern(regexp="^[0-9]{6}$") @NotBlank private String pincode;
//        @NotBlank private String city;
//        @NotBlank private String state;
//    }
//}


package com.tcs.ilp.loanverse.dto.admin;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class AddNewUserRequest {
    @NotNull  private UserDto user;
    @NotNull  private BankEmployeeDto bankEmployee; // required for bank users

    @Data
    public static class UserDto {
        @NotBlank private String firstName;
        private String middleName;
        @NotBlank private String lastName;
        @Email @NotBlank private String email;
        @Pattern(regexp = "^[0-9]{10}$") @NotBlank private String phone;
        @NotBlank @Size(min = 8) private String password;

        /** Must be one of: admin | management | loan_officer | field_officer */
        @NotBlank private String role;

        private Boolean status; // default true if null
    }

    @Data
    public static class BankEmployeeDto {
        @NotNull private Long branchId;
        @NotBlank private String empDesignation;
    }
}
