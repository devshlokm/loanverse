package com.tcs.ilp.loanverse.scheduler;


import com.tcs.ilp.loanverse.service.AuctionService;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Slf4j
@Component
public class AuctionJob {

    private final AuctionService auctionService;

    public AuctionJob(AuctionService auctionService) {
        this.auctionService = auctionService;
    }

//    @Scheduled(cron = "0 * * * * *")
//    public void performAuctionJobs() {
//        auctionService.closeExpiredAuctions(OffsetDateTime.now(ZoneOffset.UTC));
//        auctionService.openScheduledAuctions(OffsetDateTime.now(ZoneOffset.UTC));
//    }
}
