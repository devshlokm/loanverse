package com.tcs.ilp.loanverse.otp.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity @Table(name="otp_rate_limit",
        indexes=@Index(name="ix_user_action_window", columnList="userLookup,action,windowStart"))
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class OtpRateLimit {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false) private String userLookup;
    @Column(nullable=false) private String action;
    @Column(nullable=false) private OffsetDateTime windowStart;
    @Column(nullable=false) private Integer count;
}
