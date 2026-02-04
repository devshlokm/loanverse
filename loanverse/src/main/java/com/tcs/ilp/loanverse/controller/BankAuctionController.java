package com.tcs.ilp.loanverse.controller;

import com.tcs.ilp.loanverse.dto.ApiResponse;
import com.tcs.ilp.loanverse.dto.bank.AuctionListItemDto;
import com.tcs.ilp.loanverse.dto.bank.CollateralListItemDto;
import com.tcs.ilp.loanverse.entity.enums.AuctionStatus;
import com.tcs.ilp.loanverse.service.BankAuctionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;

/**
 * REST controller for the Bank Auction Dashboard.
 * Exposes: list auctions (with filters), get auction by id, list eligible collaterals for scheduling.
 */
@RestController
@RequestMapping("/bank")
@RequiredArgsConstructor
@PreAuthorize("!hasRole('CUSTOMER')")
public class BankAuctionController {

    private final BankAuctionService bankAuctionService;

    /**
     * GET /bank/get-auction-data
     * Query params: status (optional), from (ISO), to (ISO), page (default 0), size (default 100).
     * When from/to are provided, returns auctions that overlap the date range (e.g. for calendar month).
     */
    @GetMapping("/get-auction-data")
    public ApiResponse<Page<AuctionListItemDto>> getAuctions(
            @RequestParam(value = "status", required = false) String statusStr,
            @RequestParam(value = "from", required = false) String fromStr,
            @RequestParam(value = "to", required = false) String toStr,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {
        AuctionStatus status = null;
        if (statusStr != null && !statusStr.isBlank()) {
            try {
                status = AuctionStatus.valueOf(statusStr.trim());
            } catch (IllegalArgumentException ignored) {
                // leave null
            }
        }
        OffsetDateTime from = parseOffsetDateTime(fromStr);
        OffsetDateTime to = parseOffsetDateTime(toStr);
        Page<AuctionListItemDto> result = bankAuctionService.getAuctions(status, from, to, page, size);
        return ApiResponse.ok(result, "");
    }

    /**
     * GET /bank/get-auction-id?auction_id=
     */
    @GetMapping("/get-auction-id")
    public ApiResponse<AuctionListItemDto> getAuctionById(@RequestParam("auction_id") Long auctionId) {
        AuctionListItemDto dto = bankAuctionService.getAuctionById(auctionId);
        return ApiResponse.ok(dto, "");
    }

    /**
     * GET /bank/get-auction-elligible-collaterals
     * Query params: page (default 0), size (default 20).
     */
    @GetMapping("/get-auction-elligible-collaterals")
    public ApiResponse<Page<CollateralListItemDto>> getEligibleCollaterals(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<CollateralListItemDto> result = bankAuctionService.getEligibleCollaterals(page, size);
        return ApiResponse.ok(result, "");
    }

    private static OffsetDateTime parseOffsetDateTime(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return OffsetDateTime.parse(value);
        } catch (Exception ignored) {
            return null;
        }
    }
}
