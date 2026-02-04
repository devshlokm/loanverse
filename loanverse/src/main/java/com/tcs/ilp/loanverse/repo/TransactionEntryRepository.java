
// src/main/java/com/tcs/ilp/loanverse/repo/TransactionEntryRepository.java
package com.tcs.ilp.loanverse.repo;

import com.tcs.ilp.loanverse.entity.TransactionEntry;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;

public interface TransactionEntryRepository extends JpaRepository<TransactionEntry, Long> {
    @Query("""
           select t from TransactionEntry t
           where t.loan.loanId = :loanId
             and (coalesce(:start, t.timeStamp) <= t.timeStamp)
             and (coalesce(:end, t.timeStamp) >= t.timeStamp)
           order by t.timeStamp desc
           """)
    Page<TransactionEntry> findAccountStatement(
            @Param("loanId") Long loanId,
            @Param("start") OffsetDateTime start,
            @Param("end") OffsetDateTime end,
            Pageable pageable);


    Page<TransactionEntry> findByLoan_LoanId(Long loanId, Pageable pageable);
    Page<TransactionEntry> findByLoan_LoanIdAndTimeStampBetween(Long loanId, OffsetDateTime from, OffsetDateTime to, Pageable pageable);

}
