package com.tcs.ilp.loanverse.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "branch")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Branch {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "branch_id")
    private Long branchId;

    @Column(name = "branch_name", nullable = false)
    private String branchName;

    @Column(name = "branch_address", nullable = false)
    private String branchAddress;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "state", length = 100)
    private String state;

    // JSONB array of pincode strings
    @Column(name = "serviceable_pincodes", nullable = false, columnDefinition = "jsonb")
    private String serviceablePincodes;
}
