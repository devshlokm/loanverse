package com.tcs.ilp.loanverse.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "bank_employee")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BankEmployee {
    @Id
    @Column(name = "user_id")
    private Long userId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id")
    private Branch branch;

    @Column(name = "emp_designation", nullable = false)
    private String empDesignation;
}
