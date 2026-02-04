package com.tcs.ilp.loanverse.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "bidding")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Bidding {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "bidding_id")
    private Long biddingId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auction_id", nullable = false)
    private Auction auction;

    @Column(name = "bid_amt", nullable = false, precision = 19, scale = 2)
    private BigDecimal bidAmt;

    @Column(name = "time_stamp", nullable = false)
    private OffsetDateTime timeStamp;
}
