package com.tcs.ilp.loanverse.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.tcs.ilp.loanverse.entity.enums.AuctionStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "auction")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Auction {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "auction_id")
    private Long auctionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "collateral_id", nullable = false)
    private Collateral collateral;

    @Column(name = "min_bid_value", nullable = false, precision = 19, scale = 2)
    private BigDecimal minBidValue;

    @Column(name = "starting_time", nullable = false)
    private OffsetDateTime startingTime;

    @Column(name = "ending_time", nullable = false)
    private OffsetDateTime endingTime;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "creator_user_id", nullable = false)
    @JsonIgnore
    private User creatorUser;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "status", nullable = false, columnDefinition = "auction_status")
    private AuctionStatus status;

    // Nullable FK to bidding(bidding_id)
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "winning_bid_id")
    @JsonIgnore
    private Bidding winningBid;
}
