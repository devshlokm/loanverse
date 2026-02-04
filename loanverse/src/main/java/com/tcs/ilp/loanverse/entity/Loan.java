package com.tcs.ilp.loanverse.entity;

// import com.tcs.ilp.loanverse.entity.converter.LoanStatusTypeConverter;
import com.tcs.ilp.loanverse.entity.enums.LoanStatusType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "loans")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Loan {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "loan_id")
    private Long loanId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "current_interest_rate", nullable = false)
    private Double currentInterestRate;

    @Column(name = "total_outstanding", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalOutstanding;

    @Column(name = "total_limit", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalLimit;

//    @Convert(converter = LoanStatusTypeConverter.class)
    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "status", nullable = false, columnDefinition = "loan_status_type")
    private LoanStatusType status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id")
    private Branch branch;

    @Column(name = "created_at")
    private OffsetDateTime createdAt;

    @Column(name = "ltv_ratio")
    private Double ltvRatio;
}
