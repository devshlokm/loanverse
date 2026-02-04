package com.tcs.ilp.loanverse.entity;


import com.tcs.ilp.loanverse.entity.enums.EmploymentType;
import jakarta.persistence.*;
import lombok.*;
import jakarta.persistence.Column;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.JdbcType;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;

@Entity
@Table(name = "income_details")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class IncomeDetails {
    @Id
    @Column(name = "loan_application_id")
    private Long loanApplicationId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "loan_application_id")
    private LoanApplication loanApplication;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "salaried_or_self_employed", nullable = false, columnDefinition = "employment_type")
    private EmploymentType salariedOrSelfEmployed;

    @Column(name = "company_name", nullable = false)
    private String companyName;

    @Column(name = "gross_annual_income", nullable = false, precision = 19, scale = 2)
    private BigDecimal grossAnnualIncome;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "address_id")
    private Address address;

    @Column(name = "designation", nullable = false)
    private String designation;


    @Column(name = "gst_number",
            columnDefinition = "char(15)")
    @JdbcTypeCode(SqlTypes.CHAR)
    @Size(min = 15, max = 15)
    @Pattern(regexp = "^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$")
    private String gstNumber;

    @Column(name = "account_no", nullable = false, length = 20)
    private String accountNo;


    @Column(name = "ifsc",
            columnDefinition = "char(11)")
    @JdbcTypeCode(SqlTypes.CHAR)
    @Size(min = 11, max = 11)
    @Pattern(regexp = "^[A-Z]{4}0[0-9A-Z]{6}$")
    private String ifsc;

    @Column(name = "itr_proof") private String itrProof;
    @Column(name = "pay_slip") private String paySlip;
    @Column(name = "bank_statement") private String bankStatement;
}

