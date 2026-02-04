package com.tcs.ilp.loanverse.service;

import com.tcs.ilp.loanverse.dto.config.ValidationResult;
import com.tcs.ilp.loanverse.dto.cust.LoanValidationsDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;

@Service
@RequiredArgsConstructor
public class ConfigValidationService {

    private final ConfigQueryService configQueryService;

    /**
     * Validates inputs against JSON-configured rules for the given loanType.
     *
     * @param loanType            e.g., "home_loan", "auto_loan", "personal_loan_property", ...
     * @param loanAmount          requested/declared amount from stateJson
     * @param tenureMonths        requested tenure in months from stateJson
     * @param moratoriumMonths    optional; pass 0 if absent in stateJson
     * @param collateralValuation valuation declared in stateJson (if collateral_required)
     * @param dateOfBirth         from customer_profile for the current user
     * @return ValidationResult with valid=true if all checks pass, else errors populated
     */
    public ValidationResult validate(String loanType,
                                     BigDecimal loanAmount,
                                     Integer tenureMonths,
                                     Integer moratoriumMonths,
                                     BigDecimal collateralValuation,
                                     LocalDate dateOfBirth) {

        ValidationResult vr = ValidationResult.builder().build();
        LoanValidationsDto v = configQueryService.getValidations(loanType);

        int tenure = tenureMonths != null ? tenureMonths : 0;
        int moratorium = moratoriumMonths != null ? moratoriumMonths : 0;

        // ---------- Age checks ----------
        if (dateOfBirth != null) {
            Integer minAge = v.getMin_age_years();
            Integer maxAgeAtMaturity = v.getMax_age_at_maturity_years();

            int ageNow = Period.between(dateOfBirth, LocalDate.now()).getYears();
            if (minAge != null && ageNow < minAge) {
                vr.add("min_age_violation", ageNow, minAge);
            }
            if (maxAgeAtMaturity != null) {
                int maturityAge = ageNow + (int) Math.ceil((tenure + moratorium) / 12.0);
                if (maturityAge > maxAgeAtMaturity) {
                    vr.add("max_age_at_maturity_violation", maturityAge, maxAgeAtMaturity);
                }
            }
        }

        // ---------- Amount checks ----------
        if (loanAmount != null && v.getMin_loan_amount() != null) {
            if (loanAmount.compareTo(v.getMin_loan_amount()) < 0) {
                vr.add("min_amount_violation", loanAmount, v.getMin_loan_amount());
            }
        }
        if (loanAmount != null && v.getMax_loan_amount() != null) {
            if (loanAmount.compareTo(v.getMax_loan_amount()) > 0) {
                vr.add("max_amount_violation", loanAmount, v.getMax_loan_amount());
            }
        }

        // ---------- Tenure checks ----------
        if (v.getMin_tenure_months() != null && tenure < v.getMin_tenure_months()) {
            vr.add("min_tenure_violation", tenure, v.getMin_tenure_months());
        }
        if (v.getMax_tenure_months() != null && tenure > v.getMax_tenure_months()) {
            vr.add("max_tenure_violation", tenure, v.getMax_tenure_months());
        }

        // ---------- Moratorium checks ----------
        if (v.getMax_moratorium_months() != null && moratorium > v.getMax_moratorium_months()) {
            vr.add("max_moratorium_violation", moratorium, v.getMax_moratorium_months());
        }

        // ---------- Collateral / LTV checks ----------
        if (Boolean.TRUE.equals(v.getCollateral_required())) {
            if (collateralValuation == null) {
                vr.add("collateral_required", null, true);
            } else if (v.getMax_ltv_percent() != null && loanAmount != null && loanAmount.signum() > 0) {
                BigDecimal ltv = loanAmount
                        .divide(collateralValuation, 6, RoundingMode.HALF_UP)
                        .multiply(BigDecimal.valueOf(100));
                if (ltv.compareTo(v.getMax_ltv_percent()) > 0) {
                    vr.add("max_ltv_violation", ltv, v.getMax_ltv_percent());
                }
            }
        }

        return vr;
    }

    public ValidationResult validate(String loanType,
                                     LocalDate dateOfBirth) {

        ValidationResult vr = ValidationResult.builder().build();
        LoanValidationsDto v = configQueryService.getValidations(loanType);


        // ---------- Age checks ----------
        if (dateOfBirth != null) {
            Integer minAge = v.getMin_age_years();
            

            int ageNow = Period.between(dateOfBirth, LocalDate.now()).getYears();
            if (minAge != null && ageNow < minAge) {
                vr.add("min_age_violation", ageNow, minAge);
            }

        }

        // ---------- Amount checks ----------


        return vr;
    }
}