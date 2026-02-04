package com.tcs.ilp.loanverse.dto.bank;


import com.tcs.ilp.loanverse.entity.Collateral;
import com.tcs.ilp.loanverse.entity.Loan;
import lombok.Data;

@Data
public class CollateralDto {
    private Collateral collateral;
    private Loan loan;
}
