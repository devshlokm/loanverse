package com.tcs.ilp.loanverse.entity;


import com.tcs.ilp.loanverse.entity.enums.LoanType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;

@Entity
@Table(name = "loan_application_detail")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LoanApplicationDetail {
    @Id
    @Column(name = "loan_application_id")
    private Long loanApplicationId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "loan_application_id")
    private LoanApplication loanApplication;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "loan_type", nullable = false, columnDefinition = "loan_type")
    private LoanType loanType;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", unique = true)
    private Task task;

    @Column(name = "reject_reason")
    private String rejectReason;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id")
    private Branch branch;

    @Column(name = "field_check_list", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String fieldCheckList;

    @Column(name = "loan_officer_check_list", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String loanOfficerCheckList;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_id")
    private Loan loan;

    @Column(name = "address_proof")
    private String addressProof;

    @Column(name = "id_proof")
    private String idProof;

    @Column(name = "terms_and_condition", nullable = false)
    private Boolean termsAndCondition;

    @Column(name = "loan_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal loanAmount;

    @Column(name = "loan_tenure", nullable = false)
    private Integer loanTenure;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "collateral_id")
    private Collateral collateral;

    @Column(name = "moratorium_months")
    private Integer moratoriumMonths;
}
