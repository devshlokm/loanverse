// src/main/java/com/tcs/ilp/loanverse/dto/apply/EmployerAddressSpec.java
package com.tcs.ilp.loanverse.dto.apply;

import jakarta.validation.constraints.*;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class EmployerAddressSpec {
    @NotBlank private String addressLine1;
    private String addressLine2;
    @NotBlank @Pattern(regexp = "^[0-9]{6}$") private String pincode;
    @NotBlank private String city;
    @NotBlank private String state;
}