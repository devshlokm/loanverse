package com.tcs.ilp.loanverse.dto.apply;

import com.fasterxml.jackson.annotation.*;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "loanType", visible = true)
@JsonSubTypes({
        @JsonSubTypes.Type(value = PersonalNoCollateralLoan.class,   name = "personal_loan_no_collateral"),
        @JsonSubTypes.Type(value = HomeLoan.class,                    name = "home_loan"),
        @JsonSubTypes.Type(value = AutoLoan.class,                    name = "auto_loan"),
        @JsonSubTypes.Type(value = PersonalPropertyLoan.class,        name = "personal_loan_property"),
        @JsonSubTypes.Type(value = PersonalAutoLoan.class,            name = "personal_loan_auto"),
        @JsonSubTypes.Type(value = PersonalJewelleryLoan.class,       name = "personal_loan_jewellery"),
        @JsonSubTypes.Type(value = PersonalSecuritiesLoan.class,      name = "personal_loan_securities")
})
public interface LoanSpec {
    String getLoanType();
    BigDecimal getLoanAmount();
    Integer getLoanTenure();
    Boolean getTermsAndCondition();
}

/** Common base for shared fields */
@Getter @Setter
abstract class BaseLoanSpec implements LoanSpec {
    @NotNull private String loanType;            // must match enum name exactly
    @NotNull @DecimalMin("1") private BigDecimal loanAmount;
    @NotNull @Min(1) private Integer loanTenure;
    @NotNull @AssertTrue private Boolean termsAndCondition;
}