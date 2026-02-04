package com.tcs.ilp.loanverse.entity;


import com.tcs.ilp.loanverse.entity.enums.SecuritiesType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;

@Entity
@Table(name = "securities")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Securities {
    @Id
    @Column(name = "collateral_id")
    private Long collateralId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "collateral_id")
    private Collateral collateral;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "type", nullable = false, columnDefinition = "securities_type")
    private SecuritiesType type;

    @Column(name = "isin", nullable = false, length = 12)
    private String isin;

    @Column(name = "quantity", nullable = false)
    private Double quantity;

    @Column(name = "demat_account_number", nullable = false, length = 20)
    private String dematAccountNumber;

    @Column(name = "ownership_documents", nullable = false)
    private String ownershipDocuments;
}

