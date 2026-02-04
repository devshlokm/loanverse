package com.tcs.ilp.loanverse.entity;


import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;

@Entity
@Table(name = "kfs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Kfs {
    @Id
    @Column(name = "loan_application_id")
    private Long loanApplicationId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "loan_application_id")
    private LoanApplication loanApplication;

    @Column(name = "loan_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal loanAmount;

    @Column(name = "loan_tenure", nullable = false)
    private Integer loanTenure;

    @Column(name = "loan_interest_rate", nullable = false)
    private Double loanInterestRate;

    @Column(name = "repayment_schedule", nullable = false, columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String repaymentSchedule;

    @Column(name = "monthly_emi", nullable = false, precision = 19, scale = 2)
    private BigDecimal monthlyEmi;
}
