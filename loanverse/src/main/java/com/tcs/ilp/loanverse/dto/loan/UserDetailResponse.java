
package com.tcs.ilp.loanverse.dto.loan;

import lombok.*;
import java.time.LocalDate;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class UserDetailResponse {
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class UserDto {
        private Long userId;
        private String firstName;
        private String middleName;
        private String lastName;
        private String email;
        private String phone;
        private String role;
        private Boolean status;
    }
    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ProfileDto {
        private LocalDate dateOfBirth;
        private String pan;
        private String aadhar;
        private String addressLine1;
        private String addressLine2;
        private String pincode;
        private String city;
        private String state;
    }

    private UserDto user;
    private ProfileDto customerProfile;
}
