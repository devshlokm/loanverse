package com.tcs.ilp.loanverse.dto.branch;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PincodeLocationDto {
    private String pincode;
    private String city;
    private String state;
    private boolean serviceable;
}
