package com.tcs.ilp.loanverse.entity;


//import com.tcs.ilp.loanverse.entity.converter.AutoTypeConverter;
import com.tcs.ilp.loanverse.entity.enums.AutoType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;

@Entity
@Table(name = "auto")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Auto {
    @Id
    @Column(name = "collateral_id")
    private Long collateralId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "collateral_id")
    private Collateral collateral;

//    @Convert(converter = AutoTypeConverter.class)
    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "type", nullable = false, columnDefinition = "auto_type")
    private AutoType type;

    @Column(name = "make", nullable = false) private String make;
    @Column(name = "model", nullable = false) private String model;
    @Column(name = "purchase_year", nullable = false) private Short purchaseYear;

    @Column(name = "ownership_document", nullable = false)
    private String ownershipDocument;
}
