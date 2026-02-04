
// src/main/java/com/tcs/ilp/loanverse/repo/LoanRepository.java
package com.tcs.ilp.loanverse.repo;

import com.tcs.ilp.loanverse.entity.Loan;
import com.tcs.ilp.loanverse.entity.enums.LoanStatusType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;


public interface LoanRepository extends JpaRepository<Loan, Long> {

    @Query("select l from Loan l where (:status is null or l.status = :status)")
    Page<Loan> findAllByStatus(@Param("status") LoanStatusType status, Pageable pageable);

    @Query("""
   select l from Loan l
   where (:userId is null or l.user.userId = :userId)
     and (:branchId is null or (l.branch is not null and l.branch.branchId = :branchId))
     and (:status is null or cast(l.status as string) = :status)
     and (cast(:fromTs as timestamp) is null or l.createdAt >= :fromTs)
     and (cast(:toTs as timestamp) is null or l.createdAt <= :toTs)
     and (:minOutstanding is null or l.totalOutstanding >= :minOutstanding)
     and (:maxOutstanding is null or l.totalOutstanding <= :maxOutstanding)
     and (:ltvMin is null or l.ltvRatio >= :ltvMin)
     and (:ltvMax is null or l.ltvRatio <= :ltvMax)
""")
    Page<Loan> search(
            @Param("userId") Long userId,
            @Param("branchId") Long branchId,
            @Param("status") String status, // <— change to String
            @Param("fromTs") java.time.OffsetDateTime fromTs,
            @Param("toTs") java.time.OffsetDateTime toTs,
            @Param("minOutstanding") java.math.BigDecimal minOutstanding,
            @Param("maxOutstanding") java.math.BigDecimal maxOutstanding,
            @Param("ltvMin") Double ltvMin,
            @Param("ltvMax") Double ltvMax,
            Pageable pageable
    );



    Page<Loan> findByUser_UserId(Long userId, Pageable pageable);
    Page<Loan> findByBranch_BranchId(Long branchId, Pageable pageable);
    Page<Loan> findByStatus(LoanStatusType status, Pageable pageable);
    Page<Loan> findByBranch_BranchIdAndStatus(Long branchId, LoanStatusType status, Pageable pageable);


}
