package com.tcs.ilp.loanverse.entity;



import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "property")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PropertyCollateral {
    @Id
    @Column(name = "collateral_id")
    private Long collateralId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "collateral_id")
    private Collateral collateral;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "address_id")
    private Address address;

    @Column(name = "area", nullable = false)
    private Double area;

    @Column(name = "legal_clearance", nullable = false)
    private Boolean legalClearance;

    @Column(name = "property_documents", nullable = false)
    private String propertyDocuments;
}
