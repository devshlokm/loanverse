
// src/main/java/com/tcs/ilp/loanverse/service/AuctionService.java
package com.tcs.ilp.loanverse.service;

import com.tcs.ilp.loanverse.dto.auction.ApplyAuctionRequest;
import com.tcs.ilp.loanverse.dto.auction.LiveBiddingStatusDto;
import com.tcs.ilp.loanverse.dto.auction.PlaceBidRequest;
import com.tcs.ilp.loanverse.dto.auction.ScheduleAuctionRequest;
import com.tcs.ilp.loanverse.dto.bank.AuctionListItemDto;
import com.tcs.ilp.loanverse.entity.*;
import com.tcs.ilp.loanverse.entity.enums.*;
import com.tcs.ilp.loanverse.exception.*;
import com.tcs.ilp.loanverse.repo.*;
import com.tcs.ilp.loanverse.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuctionService {

    private final AuctionRepository auctionRepo;
    private final AuctionApplicationRepository auctionAppRepo;
    private final BiddingRepository biddingRepo;
    private final LiveBiddingBroadcaster liveBiddingBroadcaster;

    private final CollateralRepository collateralRepo;
    private final TaskRepository taskRepo;
    private final UserRepository userRepo;
    private final BankEmployeeRepository bankEmpRepo;

    // bank: search auctions (initialize collateral so JSON serialization does not trigger LazyInitializationException)
    // Use sentinel dates when from/to are null so PostgreSQL always gets typed parameters (avoids "could not determine data type of parameter")
    @Transactional(readOnly = true)
    public Page<Auction> searchAuctions(AuctionStatus status, OffsetDateTime from, OffsetDateTime to, Pageable pageable) {
        OffsetDateTime fromTs = from != null ? from : OffsetDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime toTs = to != null ? to : OffsetDateTime.of(2100, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC);
        Page<Auction> page = status == null
                ? auctionRepo.searchNoStatus(fromTs, toTs, pageable)
                : auctionRepo.searchWithStatus(status, fromTs, toTs, pageable);
        page.getContent().forEach(a -> {
            if (a.getCollateral() != null) a.getCollateral().getCollateralId();
        });
        return page;
    }

    // bank: get auction (initialize collateral for serialization)
    @Transactional(readOnly = true)
    public Auction getAuction(Long id) {
        Auction a = auctionRepo.findById(id).orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Auction not found"));
        if (a.getCollateral() != null) a.getCollateral().getCollateralId();
        return a;
    }

    /** Bank: search auctions as DTOs (stable JSON, no lazy serialization). */
    @Transactional(readOnly = true)
    public Page<AuctionListItemDto> searchAuctionsAsDto(AuctionStatus status, OffsetDateTime from, OffsetDateTime to, Pageable pageable) {
        Page<Auction> page = searchAuctions(status, from, to, pageable);
        List<AuctionListItemDto> content = page.getContent().stream().map(this::toAuctionListItemDto).collect(Collectors.toList());
        return new PageImpl<>(content, page.getPageable(), page.getTotalElements());
    }

    /** Bank: get single auction as DTO. */
    @Transactional(readOnly = true)
    public AuctionListItemDto getAuctionAsDto(Long id) {
        Auction a = getAuction(id);
        return toAuctionListItemDto(a);
    }

    private AuctionListItemDto toAuctionListItemDto(Auction a) {
        var dto = AuctionListItemDto.builder()
                .auctionId(a.getAuctionId())
                .minBidValue(a.getMinBidValue())
                .startingTime(a.getStartingTime())
                .endingTime(a.getEndingTime())
                .createdAt(a.getCreatedAt())
                .status(a.getStatus() != null ? a.getStatus().name() : null)
                .build();
        if (a.getCollateral() != null) {
            var c = a.getCollateral();
            dto.setCollateralId(c.getCollateralId());
            dto.setCollateralType(c.getCollateralType() != null ? c.getCollateralType().name() : null);
            dto.setValuation(c.getValuation());
        }
        return dto;
    }

    // bank: schedule new auction
    @Transactional
    public Long scheduleAuction(ScheduleAuctionRequest req) {
        var collateral = collateralRepo.findById(req.getCollateralId())
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Collateral not found"));

        var creator = userRepo.findById(SecurityUtils.currentUserIdOrThrow())
                .orElseThrow(() -> new ApiException(ErrorCode.UNAUTHORIZED, "Unauthorized"));

        if (req.getEndingTime().isBefore(req.getStartingTime()))
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "End time must be after start time");

        var auction = Auction.builder()
                .collateral(collateral)
                .minBidValue(req.getMinBidValue())
                .startingTime(req.getStartingTime())
                .endingTime(req.getEndingTime())
                .createdAt(OffsetDateTime.now())
                .creatorUser(creator)
                .status(req.getStatus())
                .build();
        auctionRepo.save(auction);
        return auction.getAuctionId();
    }

    // cust: apply to auction (also create task, assigned to branch manager like loan application to loan officer)
    @Transactional
    public Long applyAuction(ApplyAuctionRequest req) {
        var user = userRepo.findById(SecurityUtils.currentUserIdOrThrow())
                .orElseThrow(() -> new ApiException(ErrorCode.UNAUTHORIZED, "Unauthorized"));
        var auction = auctionRepo.findById(req.getAuctionId())
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Auction not found"));

        var aa = AuctionApplication.builder()
                .user(user)
                .auction(auction)
                .createdAt(OffsetDateTime.now())
                .status(AuctionApplicationStatusType.under_review)
                .netWorthCertificateDocument(req.getNetWorthCertificateDocument())
                .identityProofDocument(req.getIdentityProofDocument())
                .termsAndCondition(req.getTermsAndCondition())
                .build();
        auctionAppRepo.save(aa);

        // Assign task to branch manager (same pattern as loan application -> loan officer)
        var collateral = auction.getCollateral();
        if (collateral == null || collateral.getBranch() == null)
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Auction collateral has no branch");
        Long branchId = collateral.getBranch().getBranchId();
        var bmUser = userRepo.findById(
                bankEmpRepo.findLeastLoadedBranchManager(branchId)
                        .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "No branch manager available for auction branch")))
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Branch manager not found"));

        var task = Task.builder()
                .type(TaskType.auction_application)
                .dueDate(OffsetDateTime.now().plusDays(1))
                .user(bmUser)
                .logs("{\"auction_application_id\":" + aa.getAuctionApplicationId() + "}")
                .status("open")
                .build();
        taskRepo.save(task);

        aa.setTask(task);
        auctionAppRepo.save(aa);

        return aa.getAuctionApplicationId();
    }


    // bank: approve/reject auction application
    @Transactional
    public void decideAuctionApplication(Long auctionApplicationId, boolean approve) {
        var aa = auctionAppRepo.findById(auctionApplicationId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Auction application not found"));
        aa.setStatus(approve ? AuctionApplicationStatusType.approved : AuctionApplicationStatusType.rejected);
        auctionAppRepo.save(aa);
    }

    // cust: open auctions
    @Transactional(readOnly = true)
    public Page<Auction> openAuctions(Pageable pageable) {
        return auctionRepo.openAuctions(pageable, AuctionStatus.scheduled, AuctionStatus.live);
    }

    // cust: my auctions (initialize auction so it serializes in response)
    @Transactional(readOnly = true)
    public Page<AuctionApplication> myAuctions(Pageable pageable) {
        Long uid = SecurityUtils.currentUserIdOrThrow();
        Page<AuctionApplication> page = auctionAppRepo.findMy(uid, pageable);
        page.getContent().forEach(aa -> {
            if (aa.getAuction() != null) {
                aa.getAuction().getAuctionId();
                aa.getAuction().getStatus();
                aa.getAuction().getMinBidValue();
            }
        });
        return page;
    }

    // cust: place bid (auction must be live, user must have approved application)
    @Transactional
    public Long placeBid(PlaceBidRequest req) {
        Long uid = SecurityUtils.currentUserIdOrThrow();
        User user = userRepo.findById(uid).orElseThrow(() -> new ApiException(ErrorCode.UNAUTHORIZED, "Unauthorized"));
        Auction auction = auctionRepo.findById(req.getAuctionId())
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Auction not found"));
        if (auction.getStatus() != AuctionStatus.live)
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Auction is not live");
        if (req.getBidAmt().compareTo(auction.getMinBidValue()) < 0)
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Bid amount must be at least " + auction.getMinBidValue());
        auctionAppRepo.findByUser_UserIdAndAuction_AuctionIdAndStatus(uid, req.getAuctionId(), AuctionApplicationStatusType.approved)
                .orElseThrow(() -> new ApiException(ErrorCode.VALIDATION_ERROR, "You must have an approved application for this auction to bid"));
        Bidding bid = Bidding.builder()
                .user(user)
                .auction(auction)
                .bidAmt(req.getBidAmt())
                .timeStamp(OffsetDateTime.now())
                .build();
        biddingRepo.save(bid);
        return bid.getBiddingId();
    }

    public int closeExpiredAuctions(OffsetDateTime now) {
        return auctionRepo.closeExpiredAuctionsNative(now);
    }
    public int openScheduledAuctions(OffsetDateTime now){ return auctionRepo.openLiveAuctionsNative(now); }

    /** Live bidding: stateless status for an auction (auction status is driven by batches). */
    @Transactional(readOnly = true)
    public LiveBiddingStatusDto getLiveBiddingStatus(Long auctionId) {
        Long uid = SecurityUtils.currentUserIdOrThrow();
        Auction auction = auctionRepo.findById(auctionId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Auction not found"));
        BigDecimal currentHighest = null;
        if (auction.getWinningBid() != null) {
            currentHighest = auction.getWinningBid().getBidAmt();
        }
        boolean applicationApproved = auctionAppRepo
                .findByUser_UserIdAndAuction_AuctionIdAndStatus(uid, auctionId, AuctionApplicationStatusType.approved)
                .isPresent();
        boolean isLive = auction.getStatus() == AuctionStatus.live;
        return LiveBiddingStatusDto.builder()
                .auctionId(auction.getAuctionId())
                .status(auction.getStatus() != null ? auction.getStatus().name() : null)
                .minBidValue(auction.getMinBidValue())
                .currentHighestBid(currentHighest)
                .endingTime(auction.getEndingTime())
                .applicationApproved(applicationApproved)
                .canBid(applicationApproved && isLive)
                .build();
    }

    /**
     * Place a bid in live auction: validate application approved and auction live (batch-handled),
     * then if bid is higher than current highest, save bid and set auction.winningBid.
     * Broadcasts new highest to SSE subscribers.
     */
    @Transactional
    public BigDecimal placeBidLive(Long auctionId, BigDecimal bidAmt) {
        Long uid = SecurityUtils.currentUserIdOrThrow();
        User user = userRepo.findById(uid).orElseThrow(() -> new ApiException(ErrorCode.UNAUTHORIZED, "Unauthorized"));
        Auction auction = auctionRepo.findByIdWithWinningBid(auctionId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Auction not found"));
        if (auction.getStatus() != AuctionStatus.live) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Auction is not live");
        }
        Optional<AuctionApplication> app = auctionAppRepo.findByUser_UserIdAndAuction_AuctionIdAndStatus(
                uid, auctionId, AuctionApplicationStatusType.approved);
        if (app.isEmpty()) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "You must have an approved application for this auction to bid");
        }
        if (bidAmt.compareTo(auction.getMinBidValue()) < 0) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Bid amount must be at least " + auction.getMinBidValue());
        }
        BigDecimal currentHighest = auction.getWinningBid() != null
                ? auction.getWinningBid().getBidAmt()
                : null;
        if (currentHighest != null && bidAmt.compareTo(currentHighest) <= 0) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Bid must be higher than current highest: " + currentHighest);
        }
        Bidding bid = Bidding.builder()
                .user(user)
                .auction(auction)
                .bidAmt(bidAmt)
                .timeStamp(OffsetDateTime.now())
                .build();
        biddingRepo.save(bid);
        auction.setWinningBid(bid);
        auctionRepo.save(auction);
        liveBiddingBroadcaster.broadcastHighestBid(auctionId, bidAmt);
        return bidAmt;
    }
}
