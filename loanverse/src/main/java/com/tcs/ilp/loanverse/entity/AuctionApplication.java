package com.tcs.ilp.loanverse.entity;


import com.tcs.ilp.loanverse.entity.enums.AuctionApplicationStatusType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;

import java.time.OffsetDateTime;

@Entity
@Table(name = "auction_application")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuctionApplication {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "auction_application_id")
    private Long auctionApplicationId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auction_id", nullable = false)
    private Auction auction;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "status", nullable = false, columnDefinition = "auction_application_status_type")
    private AuctionApplicationStatusType status;

    @Column(name = "net_worth_certificate_document", nullable = false)
    private String netWorthCertificateDocument;

    @Column(name = "identity_proof_document", nullable = false)
    private String identityProofDocument;

    @Column(name = "terms_and_condition", nullable = false)
    private Boolean termsAndCondition;




    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", unique = true)
    private Task task;

}

