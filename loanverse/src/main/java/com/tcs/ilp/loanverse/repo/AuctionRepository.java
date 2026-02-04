
// src/main/java/com/tcs/ilp/loanverse/repo/AuctionRepository.java
package com.tcs.ilp.loanverse.repo;

import com.tcs.ilp.loanverse.entity.Auction;
import com.tcs.ilp.loanverse.entity.enums.AuctionStatus;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import org.springframework.transaction.annotation.Transactional;

public interface AuctionRepository extends JpaRepository<Auction, Long> {
    /** When status is non-null: filter by status and date range. fromTs/toTs must be non-null (use sentinels in service). */
    @Query("""
   select a from Auction a
   where a.status = :status
     and a.startingTime >= :fromTs
     and a.endingTime <= :toTs
""")
    Page<Auction> searchWithStatus(
            @Param("status") AuctionStatus status,
            @Param("fromTs") OffsetDateTime fromTs,
            @Param("toTs") OffsetDateTime toTs,
            Pageable pageable
    );

    /** When status is null: filter by date range only. fromTs/toTs must be non-null (use sentinels in service). */
    @Query("""
   select a from Auction a
   where a.startingTime >= :fromTs
     and a.endingTime <= :toTs
""")
    Page<Auction> searchNoStatus(
            @Param("fromTs") OffsetDateTime fromTs,
            @Param("toTs") OffsetDateTime toTs,
            Pageable pageable
    );

    /** Auctions that overlap [fromTs, toTs]: start before end of range and end after start of range (e.g. for calendar month). */
    @Query("""
   select a from Auction a
   where a.startingTime <= :toTs
     and a.endingTime >= :fromTs
""")
    Page<Auction> searchOverlapNoStatus(
            @Param("fromTs") OffsetDateTime fromTs,
            @Param("toTs") OffsetDateTime toTs,
            Pageable pageable
    );

    @Query("""
   select a from Auction a
   where a.status = :status
     and a.startingTime <= :toTs
     and a.endingTime >= :fromTs
""")
    Page<Auction> searchOverlapWithStatus(
            @Param("status") AuctionStatus status,
            @Param("fromTs") OffsetDateTime fromTs,
            @Param("toTs") OffsetDateTime toTs,
            Pageable pageable
    );



//
//    @Modifying(clearAutomatically = true, flushAutomatically = true)
//    @Transactional
//    @Query("""
//        UPDATE Auction a
//        SET a.status =
//            CASE
//                WHEN a.winningBid IS NULL THEN :can
//                ELSE :com
//            END
//        WHERE a.endingTime <= :now
//    """)
//    int closeExpiredAuctions(@Param("now") OffsetDateTime now, @Param("com") AuctionStatus com, @Param("can") AuctionStatus can);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query(value = """
    UPDATE auction a
    SET status = CASE
                   WHEN a.winning_bid_id IS NULL THEN 'canceled'::auction_status
                   ELSE 'completed'::auction_status
                 END
    WHERE a.ending_time <= :now
""", nativeQuery = true)
    int closeExpiredAuctionsNative(@Param("now") OffsetDateTime now);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query(value = """
    UPDATE auction a
    SET status = 'live'::auction_status
    WHERE a.status = 'scheduled'::auction_status
      AND a.starting_time <= :now
""", nativeQuery = true)
    int openLiveAuctionsNative(@Param("now") OffsetDateTime now);






    @Query("""
select a from Auction a
where a.status in (:s1, :s2)
""")
    Page<Auction> openAuctions(Pageable pageable,
                               @Param("s1") AuctionStatus s1,
                               @Param("s2") AuctionStatus s2);

    @Query("SELECT a FROM Auction a LEFT JOIN FETCH a.winningBid WHERE a.auctionId = :id")
    java.util.Optional<Auction> findByIdWithWinningBid(@Param("id") Long id);
}
