
// src/main/java/com/tcs/ilp/loanverse/repo/IncomeDetailsRepository.java
package com.tcs.ilp.loanverse.repo;

import com.tcs.ilp.loanverse.entity.IncomeDetails;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IncomeDetailsRepository extends JpaRepository<IncomeDetails, Long> {
    List<IncomeDetails> findByItrProofOrPaySlipOrBankStatement(String itrProof, String paySlip, String bankStatement);
}
