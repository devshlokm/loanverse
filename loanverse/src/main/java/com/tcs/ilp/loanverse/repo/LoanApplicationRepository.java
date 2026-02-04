
// src/main/java/com/tcs/ilp/loanverse/repo/LoanApplicationRepository.java
package com.tcs.ilp.loanverse.repo;

import com.tcs.ilp.loanverse.entity.LoanApplication;
import com.tcs.ilp.loanverse.entity.enums.LoanApplicationStatus;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LoanApplicationRepository extends JpaRepository<LoanApplication, Long> {
    Page<LoanApplication> findByUser_UserId(Long userId, Pageable pageable);

    @Query("""
           select la from LoanApplication la
           join fetch la.user u
           where la.user.userId = :userId
           """)
    List<LoanApplication> findAllForUserEager(@Param("userId") Long userId);

    Optional<LoanApplication> findByLoanApplicationIdAndUser_UserId(Long loanApplicationId, Long userId);


//    Optional<Object> findTopByUser_UserIdAndStatusOrderByCreatedAtDesc(Long uid, LoanApplicationStatus loanApplicationStatus);

    Optional<LoanApplication> findTopByUser_UserIdAndStatusOrderByCreatedAtDesc(
            Long userId,
            LoanApplicationStatus status
    );

}
