
// src/main/java/com/tcs/ilp/loanverse/repo/AnalyticsRepository.java
package com.tcs.ilp.loanverse.repo;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AnalyticsRepository extends JpaRepository<com.tcs.ilp.loanverse.entity.User, Long> {

    // Loans by status counts
    @Query(value = """
        select status::text as status, count(*)::bigint as cnt
        from loans
        where (:branchId is null or branch_id = :branchId)
          and (:fromTs is null or created_at >= :fromTs)
          and (:toTs is null or created_at <= :toTs)
        group by status
        """, nativeQuery = true)
    List<Object[]> loanCountsByStatus(@Param("branchId") Long branchId,
                                      @Param("fromTs") java.time.OffsetDateTime fromTs,
                                      @Param("toTs") java.time.OffsetDateTime toTs);

    // Sum aggregates
    @Query(value = """
        select coalesce(sum(total_outstanding),0), coalesce(sum(total_limit),0)
        from loans
        where (:branchId is null or branch_id = :branchId)
          and (:fromTs is null or created_at >= :fromTs)
          and (:toTs is null or created_at <= :toTs)
        """, nativeQuery = true)
    Object[] loanSums(@Param("branchId") Long branchId,
                      @Param("fromTs") java.time.OffsetDateTime fromTs,
                      @Param("toTs") java.time.OffsetDateTime toTs);

    // Applications by status
    @Query(value = """
        select status::text, count(*)::bigint
        from loan_application
        where (:fromTs is null or created_at >= :fromTs)
          and (:toTs is null or created_at <= :toTs)
        group by status
        """, nativeQuery = true)
    List<Object[]> loanAppCountsByStatus(@Param("fromTs") java.time.OffsetDateTime fromTs,
                                         @Param("toTs") java.time.OffsetDateTime toTs);

    // Time-series performance: daily buckets
    @Query(value = """
        select date_trunc(:bucket, created_at) as bucket, count(*)::bigint
        from loan_application
        where (:fromTs is null or created_at >= :fromTs)
          and (:toTs is null or created_at <= :toTs)
        group by 1
        order by 1 asc
        """, nativeQuery = true)
    List<Object[]> applicationsTimeSeries(@Param("bucket") String bucket,
                                          @Param("fromTs") java.time.OffsetDateTime fromTs,
                                          @Param("toTs") java.time.OffsetDateTime toTs);

    @Query(value = """
        select date_trunc(:bucket, created_at) as bucket, count(*)::bigint
        from loans
        where (:fromTs is null or created_at >= :fromTs)
          and (:toTs is null or created_at <= :toTs)
        group by 1
        order by 1 asc
        """, nativeQuery = true)
    List<Object[]> loansTimeSeries(@Param("bucket") String bucket,
                                   @Param("fromTs") java.time.OffsetDateTime fromTs,
                                   @Param("toTs") java.time.OffsetDateTime toTs);

    // Collateral KPIs
    @Query(value = """
        select collateral_type::text, count(*)::bigint
        from collateral
        group by collateral_type
        """, nativeQuery = true)
    List<Object[]> collateralCountsByType();

    @Query(value = """
        select status::text, count(*)::bigint
        from collateral
        group by status
        """, nativeQuery = true)
    List<Object[]> collateralCountsByStatus();

    @Query(value = """
        select coalesce(sum(valuation),0)
        from collateral
        """, nativeQuery = true)
    java.math.BigDecimal totalCollateralValuation();
}
