
// src/main/java/com/tcs/ilp/loanverse/controller/AuctionController.java
package com.tcs.ilp.loanverse.controller;

import com.tcs.ilp.loanverse.dto.ApiResponse;
import com.tcs.ilp.loanverse.dto.auction.ApplyAuctionRequest;
import com.tcs.ilp.loanverse.dto.auction.PlaceBidRequest;
import com.tcs.ilp.loanverse.dto.auction.ScheduleAuctionRequest;
import com.tcs.ilp.loanverse.entity.Auction;
import com.tcs.ilp.loanverse.entity.AuctionApplication;
// import com.tcs.ilp.loanverse.entity.enums.AuctionStatus;
import com.tcs.ilp.loanverse.service.AuctionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
// import java.time.OffsetDateTime;

@RestController
@RequiredArgsConstructor
public class AuctionController {

    private final AuctionService svc;

    // customer
    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/cust/apply-auction")
    public ApiResponse<Long> applyAuction(@Valid @RequestBody ApplyAuctionRequest req) {
        return ApiResponse.ok(svc.applyAuction(req), "Applied");
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/cust/get-open-auctions")
    public ApiResponse<Page<Auction>> openAuctions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable p = PageRequest.of(page, size);
        return ApiResponse.ok(svc.openAuctions(p), "");
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/cust/get-my-auctions")
    public ApiResponse<Page<AuctionApplication>> myAuctions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable p = PageRequest.of(page, size);
        return ApiResponse.ok(svc.myAuctions(p), "");
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/cust/place-bid")
    public ApiResponse<Long> placeBid(@Valid @RequestBody PlaceBidRequest req) {
        return ApiResponse.ok(svc.placeBid(req), "Bid placed");
    }

    // bank
    @PreAuthorize("!hasRole('CUSTOMER')")
    @PostMapping("/bank/schedule-new-auctions")
    public ApiResponse<Long> scheduleAuction(@Valid @RequestBody ScheduleAuctionRequest req) {
        return ApiResponse.ok(svc.scheduleAuction(req), "Scheduled");
    }

    @PreAuthorize("!hasRole('CUSTOMER')")
    @PostMapping("/bank/auction-application-response")
    public ApiResponse<Void> auctionAppDecision(@RequestParam("auction_application_id") Long id,
                                                @RequestParam("approve") boolean approve) {
        svc.decideAuctionApplication(id, approve);
        return ApiResponse.ok(null, "Updated");
    }



    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/cust/auctions/{id}")
    public ApiResponse<Auction> getAuctionByIdForCustomer(@PathVariable("id") Long auctionId) {
        return ApiResponse.ok(svc.getAuction(auctionId), "");
    }

}
