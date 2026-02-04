package com.tcs.ilp.loanverse.entity;


import com.tcs.ilp.loanverse.entity.enums.JewelleryType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;

@Entity
@Table(name = "jewellery")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Jewellery {
    @Id
    @Column(name = "collateral_id")
    private Long collateralId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "collateral_id")
    private Collateral collateral;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "type", nullable = false, columnDefinition = "jewellery_type")
    private JewelleryType type;

    @Column(name = "weight", nullable = false)
    private Double weight;

    @Column(name = "purity", nullable = false)
    private Double purity;

    @Column(name = "documents", nullable = false)
    private String documents;
}

