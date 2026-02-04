package com.tcs.ilp.loanverse.entity;

import com.tcs.ilp.loanverse.entity.enums.UserRole;
import jakarta.persistence.*;
import lombok.*;
import jakarta.persistence.Column;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.JdbcType;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.hibernate.type.SqlTypes;
import java.time.OffsetDateTime;


@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "first_name", nullable = false) private String firstName;
    @Column(name = "middle_name") private String middleName;
    @Column(name = "last_name", nullable = false) private String lastName;

    @Column(name = "email", nullable = false, unique = true, length = 320)
    private String email;


    @Column(name = "phone",
            columnDefinition = "char(10)",
            nullable = false,
            unique = true)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Size(min = 10, max = 10)
    @Pattern(regexp = "\\d{10}")
    private String phone;

    @Column(name = "password_hashed", nullable = false)
    private String passwordHashed;

    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "role", nullable = false, columnDefinition = "user_role")
    private UserRole role;

    @Column(name = "created_at") private OffsetDateTime createdAt;
    @Column(name = "reset_password") private Boolean resetPassword;
    @Column(name = "status") private Boolean status;


}
