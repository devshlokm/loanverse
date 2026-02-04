package com.tcs.ilp.loanverse.otp.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.OffsetDateTime;

@Entity @Table(name="otp_event")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class OtpEvent {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long otpId;

    @Column(nullable=false) private String userLookup; // email or phone
    @Column(nullable=false) private String channel;    // sms|email
    @Column(nullable=false) private String action;     // register|login|reset_password|bank_login
    @Column(nullable=false) private String otpHash;    // bcrypt
    @Column(nullable=false) private OffsetDateTime expiresAt;
    private OffsetDateTime consumedAt;
    @Column(nullable=false) private OffsetDateTime createdAt;

    @PrePersist void prePersist(){ if (createdAt==null) createdAt=OffsetDateTime.now(); }
}
