package com.tcs.ilp.loanverse.service;

import com.tcs.ilp.loanverse.dto.bank.AuctionListItemDto;
import com.tcs.ilp.loanverse.dto.bank.CollateralListItemDto;
import com.tcs.ilp.loanverse.entity.Auction;
import com.tcs.ilp.loanverse.entity.enums.AuctionStatus;
import com.tcs.ilp.loanverse.exception.ApiException;
import com.tcs.ilp.loanverse.exception.ErrorCode;
import com.tcs.ilp.loanverse.repo.AuctionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for the Bank Auction Dashboard: list auctions (with optional filters and overlap date range),
 * get auction by id, and list collateral eligible for scheduling auctions.
 */
@Service
@RequiredArgsConstructor
public class BankAuctionService {

    private final AuctionRepository auctionRepo;
    private final CollateralAdminService collateralAdminService;

    /**
     * Search auctions for the bank dashboard. Uses overlap logic when from/to are present:
     * auctions that have any day in [from, to] (e.g. calendar month). Otherwise same as contained-in range.
     */
    @Transactional(readOnly = true)
    public Page<AuctionListItemDto> getAuctions(AuctionStatus status, OffsetDateTime from, OffsetDateTime to,
                                                 int page, int size) {
        OffsetDateTime fromTs = from != null ? from : OffsetDateTime.of(1970, 1, 1, 0, 0, 0, 0, ZoneOffset.UTC);
        OffsetDateTime toTs = to != null ? to : OffsetDateTime.of(2100, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC);
        Pageable pageable = org.springframework.data.domain.PageRequest.of(page, size);

        Page<Auction> pageResult;
        if (from != null || to != null) {
            // Calendar-style: show auctions that overlap the range
            pageResult = status == null
                    ? auctionRepo.searchOverlapNoStatus(fromTs, toTs, pageable)
                    : auctionRepo.searchOverlapWithStatus(status, fromTs, toTs, pageable);
        } else {
            pageResult = status == null
                    ? auctionRepo.searchNoStatus(fromTs, toTs, pageable)
                    : auctionRepo.searchWithStatus(status, fromTs, toTs, pageable);
        }

        // Initialize lazy collateral to avoid LazyInitializationException on serialization
        pageResult.getContent().forEach(a -> {
            if (a.getCollateral() != null) a.getCollateral().getCollateralId();
        });

        List<AuctionListItemDto> content = pageResult.getContent().stream()
                .map(this::toAuctionListItemDto)
                .collect(Collectors.toList());
        return new PageImpl<>(content, pageResult.getPageable(), pageResult.getTotalElements());
    }

    /**
     * Get a single auction by id for the bank dashboard (DTO to avoid entity/lazy serialization).
     */
    @Transactional(readOnly = true)
    public AuctionListItemDto getAuctionById(Long auctionId) {
        Auction a = auctionRepo.findById(auctionId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Auction not found"));
        if (a.getCollateral() != null) a.getCollateral().getCollateralId();
        return toAuctionListItemDto(a);
    }

    /**
     * List collateral eligible for scheduling new auctions (paginated).
     */
    @Transactional(readOnly = true)
    public Page<CollateralListItemDto> getEligibleCollaterals(int page, int size) {
        return collateralAdminService.getAuctionEligibleAsDto(page, size);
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
}
