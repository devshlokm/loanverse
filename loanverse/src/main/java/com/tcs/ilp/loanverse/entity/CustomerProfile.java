package com.tcs.ilp.loanverse.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.OffsetDateTime;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
@Entity
@Table(name = "customer_profile")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CustomerProfile {
    @Id
    @Column(name = "user_id")
    private Long userId;

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dateOfBirth;


    @Column(name = "pan",
            columnDefinition = "char(10)",
            nullable = false,
            unique = true)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Size(min = 10, max = 10)
    @Pattern(regexp = "^[A-Z]{5}[0-9]{4}[A-Z]$")
    private String pan;


    @Column(name = "aadhar",
            columnDefinition = "char(12)",
            nullable = false,
            unique = true)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Size(min = 12, max = 12)
    @Pattern(regexp = "\\d{12}")
    private String aadhar;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "address_id")
    private Address address;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;
}
