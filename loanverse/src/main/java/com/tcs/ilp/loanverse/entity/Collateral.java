package com.tcs.ilp.loanverse.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.tcs.ilp.loanverse.entity.enums.CollateralStatus;
import com.tcs.ilp.loanverse.entity.enums.CollateralType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "collateral")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Collateral {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "collateral_id")
    private Long collateralId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "status", columnDefinition = "collateral_status")
    private CollateralStatus status;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "collateral_type", nullable = false, columnDefinition = "collateral_type")
    private CollateralType collateralType;

    @Column(name = "valuation", nullable = false, precision = 19, scale = 2)
    private BigDecimal valuation;

    @Column(name = "updated_last")
    private OffsetDateTime updatedLast;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id")
    @JsonIgnore
    private Branch branch;

    @Column(name = "valuation_document")
    private String valuationDocument;

    @Column(name = "noc_document")
    private String nocDocument;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_id")
    @JsonIgnore
    private Loan loan;

    @Column(name = "rate")
    private Double rate;

    @Column(name = "unit")
    private String unit;
}

