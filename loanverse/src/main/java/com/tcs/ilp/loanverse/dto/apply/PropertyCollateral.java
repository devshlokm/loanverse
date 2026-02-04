// src/main/java/com/tcs/ilp/loanverse/dto/apply/PropertyCollateral.java
package com.tcs.ilp.loanverse.dto.apply;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class PropertyCollateral {
    @NotNull @DecimalMin("0.01") private BigDecimal valuation;
    @Valid @NotNull private PropertyDetail property;

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class PropertyDetail {
        @Valid @NotNull private Address address;
        @NotNull private Double area;
        @NotNull private Boolean legal_clearance;
        @NotBlank private String property_documents;

        @Data @NoArgsConstructor @AllArgsConstructor @Builder
        public static class Address {
            @NotBlank private String addressLine1;
            private String addressLine2;
            @NotBlank @Pattern(regexp = "^[0-9]{6}$") private String pincode;
            @NotBlank private String city;
            @NotBlank private String state;
        }
    }
}