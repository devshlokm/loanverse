
// src/main/java/com/tcs/ilp/loanverse/repo/CollateralRepository.java
package com.tcs.ilp.loanverse.repo;

import com.tcs.ilp.loanverse.entity.Collateral;
import com.tcs.ilp.loanverse.entity.enums.CollateralStatus;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CollateralRepository extends JpaRepository<Collateral, Long> {
    Page<Collateral> findByStatus(CollateralStatus status, Pageable pageable);
    java.util.List<Collateral> findByUser_UserId(Long userId);
    java.util.List<Collateral> findByValuationDocumentOrNocDocument(String valuationDocument, String nocDocument);


    // src/main/java/com/tcs/ilp/loanverse/repo/CollateralRepository.java
//    @Query("""
//       select c from Collateral c
//       where (:status is null or c.status = :status)
//         and (:type is null or c.collateralType = :type)
//         and (:branchId is null or c.branch.branchId = :branchId)
//         and (:minVal is null or c.valuation >= :minVal)
//         and (:maxVal is null or c.valuation <= :maxVal)
//         and (:fromTs is null or c.createdAt >= :fromTs)
//         and (:toTs is null or c.createdAt <= :toTs)
//         and (:hasLoan is null or (:hasLoan = true and c.loan is not null) or (:hasLoan = false and c.loan is null))
//       """)
//    Page<com.tcs.ilp.loanverse.entity.Collateral> search(
//            @Param("status") com.tcs.ilp.loanverse.entity.enums.CollateralStatus status,
//            @Param("type") com.tcs.ilp.loanverse.entity.enums.CollateralType type,
//            @Param("branchId") Long branchId,
//            @Param("minVal") java.math.BigDecimal minVal,
//            @Param("maxVal") java.math.BigDecimal maxVal,
//            @Param("fromTs") java.time.OffsetDateTime fromTs,
//            @Param("toTs") java.time.OffsetDateTime toTs,
//            @Param("hasLoan") Boolean hasLoan,
//            org.springframework.data.domain.Pageable pageable
//    );
    @Query("""
   select c from Collateral c
   where c.status           = coalesce(:status, c.status)
     and c.collateralType   = coalesce(:type, c.collateralType)
     and c.branch.branchId  = coalesce(:branchId, c.branch.branchId)
     and c.valuation        >= coalesce(:minVal, c.valuation)
     and c.valuation        <= coalesce(:maxVal, c.valuation)
     and c.createdAt        >= coalesce(:fromTs, c.createdAt)
     and c.createdAt        <= coalesce(:toTs, c.createdAt)
     and (
           :hasLoan is null
           or (:hasLoan = true  and c.loan is not null)
           or (:hasLoan = false and c.loan is null)
         )
   """)
    Page<com.tcs.ilp.loanverse.entity.Collateral> search(
            @Param("status") com.tcs.ilp.loanverse.entity.enums.CollateralStatus status,
            @Param("type") com.tcs.ilp.loanverse.entity.enums.CollateralType type,
            @Param("branchId") Long branchId,
            @Param("minVal") java.math.BigDecimal minVal,
            @Param("maxVal") java.math.BigDecimal maxVal,
            @Param("fromTs") java.time.OffsetDateTime fromTs,
            @Param("toTs") java.time.OffsetDateTime toTs,
            @Param("hasLoan") Boolean hasLoan,
            Pageable pageable
    );


}
