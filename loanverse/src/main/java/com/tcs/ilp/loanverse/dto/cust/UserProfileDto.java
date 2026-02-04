
// src/main/java/com/tcs/ilp/loanverse/dto/cust/UserProfileDto.java
package com.tcs.ilp.loanverse.dto.cust;

import lombok.*;

import java.time.LocalDate;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class UserProfileDto {
    private Long userId;
    private String firstName;
    private String middleName;
    private String lastName;
    private String email;
    private String phone;

    private LocalDate dateOfBirth;
    private String pan;
    private String aadhar;

    private String addressLine1;
    private String addressLine2;
    private String pincode;
    private String city;
    private String state;
}
