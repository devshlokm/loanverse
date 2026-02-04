package com.tcs.ilp.loanverse.entity;


import com.tcs.ilp.loanverse.entity.enums.TaskType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcType;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;

@Entity
@Table(name = "task")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Task {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "task_id")
    private Long taskId;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "type", nullable = false, columnDefinition = "task_type")
    private TaskType type;

    @Column(name = "due_date", nullable = false)
    private OffsetDateTime dueDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user; // assignee (optional)

    // JSONB logs
    @Column(name = "logs", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String logs;

    @Column(name = "status", nullable = false)
    private String status;
}
