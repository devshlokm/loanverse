package com.tcs.ilp.loanverse.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "field_task")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FieldTask {
    @Id
    @Column(name = "task_id")
    private Long taskId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "task_id")
    private Task task;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // field officer

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "loan_application_id", nullable = false)
    private LoanApplication loanApplication;

    @Column(name = "visit_date", nullable = false)
    private LocalDate visitDate;

    @Column(name = "document_path", nullable = false)
    private String documentPath;
}
