
// src/main/java/com/tcs/ilp/loanverse/repo/KfsRepository.java
package com.tcs.ilp.loanverse.repo;

import com.tcs.ilp.loanverse.entity.Kfs;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface KfsRepository extends JpaRepository<Kfs, Long> {
    Optional<Kfs> findByLoanApplication_LoanApplicationId(Long loanApplicationId);
}
