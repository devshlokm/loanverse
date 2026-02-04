package com.tcs.ilp.loanverse.entity;



import jakarta.persistence.*;
import lombok.*;
import jakarta.persistence.Column;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "address")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Address {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "address_id")
    private Long addressId;

    @Column(name = "address_line_1", nullable = false)
    private String addressLine1;

    @Column(name = "address_line_2")
    private String addressLine2;


    @Column(name = "pincode", columnDefinition = "char(6)", nullable = false)
    @JdbcTypeCode(SqlTypes.CHAR)   // <-- forces CHAR at JDBC level
    @Size(min = 6, max = 6)
    @Pattern(regexp = "\\d{6}")
    private String pincode;


    @Column(name = "city", nullable = false)
    private String city;

    @Column(name = "state", nullable = false)
    private String state;
}
