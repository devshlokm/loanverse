
// src/main/java/com/tcs/ilp/loanverse/repo/AuctionApplicationRepository.java
package com.tcs.ilp.loanverse.repo;

import com.tcs.ilp.loanverse.entity.AuctionApplication;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface AuctionApplicationRepository extends JpaRepository<AuctionApplication, Long> {
    @Query("""
           select aa from AuctionApplication aa
           where aa.user.userId = :userId
           """)
    Page<AuctionApplication> findMy(@Param("userId") Long userId, Pageable pageable);


    // src/main/java/com/tcs/ilp/loanverse/repo/AuctionApplicationRepository.java
    @Query("""
       select aa from AuctionApplication aa
       where aa.task.taskId = :taskId
       """)
    java.util.Optional<com.tcs.ilp.loanverse.entity.AuctionApplication> findByTaskId(@Param("taskId") Long taskId);

    java.util.List<AuctionApplication> findByNetWorthCertificateDocumentOrIdentityProofDocument(String netWorthCertificateDocument, String identityProofDocument);

    @Query("select aa from AuctionApplication aa where aa.user.userId = :userId and aa.auction.auctionId = :auctionId and aa.status = :status")
    java.util.Optional<AuctionApplication> findByUser_UserIdAndAuction_AuctionIdAndStatus(
            @Param("userId") Long userId, @Param("auctionId") Long auctionId, @Param("status") com.tcs.ilp.loanverse.entity.enums.AuctionApplicationStatusType status);
}
