package com.tcs.ilp.loanverse.entity;

import com.tcs.ilp.loanverse.entity.enums.NotificationType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;

import java.time.OffsetDateTime;

@Entity
@Table(name = "notification")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_id")
    private Long notificationId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "type", nullable = false, columnDefinition = "notification_type")
    private NotificationType type;

    @Column(name = "is_read", nullable = false)
    private Boolean isRead;

    @Column(name = "time_stamp", nullable = false)
    private OffsetDateTime timeStamp;

    @Column(name = "message_title", nullable = false)
    private String messageTitle;

    @Column(name = "message_body", nullable = false)
    private String messageBody;

    @Column(name = "trigger_event", nullable = false)
    private String triggerEvent;
}

