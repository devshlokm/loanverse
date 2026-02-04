package com.tcs.ilp.loanverse.dto.branch;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BranchDto {
    private Long branchId;
    private String branchName;
    private String branchAddress;
    private String city;
    private String state;
}
