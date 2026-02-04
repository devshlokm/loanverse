
// src/main/java/com/tcs/ilp/loanverse/repo/LoanApplicationDetailRepository.java
package com.tcs.ilp.loanverse.repo;

import com.tcs.ilp.loanverse.entity.LoanApplicationDetail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LoanApplicationDetailRepository extends JpaRepository<LoanApplicationDetail, Long> {
    Optional<LoanApplicationDetail> findByLoanApplication_LoanApplicationId(Long id);
    Optional<LoanApplicationDetail> findByTask_TaskId(Long taskId);
    List<LoanApplicationDetail> findByAddressProofOrIdProof(String addressProof, String idProof);
    List<LoanApplicationDetail> findByCollateral_CollateralId(Long collateralId);
}
