package com.tcs.ilp.loanverse.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory broadcaster for live auction highest-bid updates.
 * Each auction can have multiple SSE subscribers; when the highest bid changes we push to all.
 */
@Component
@Slf4j
public class LiveBiddingBroadcaster {

    private static final long SSE_TIMEOUT_MS = 300_000; // 5 min

    /** auctionId -> set of SseEmitters */
    private final Map<Long, Map<String, SseEmitter>> auctionSubscribers = new ConcurrentHashMap<>();

    public SseEmitter subscribe(Long auctionId) {
        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT_MS);
        String key = "emitter-" + System.currentTimeMillis() + "-" + Math.random();
        auctionSubscribers
                .computeIfAbsent(auctionId, k -> new ConcurrentHashMap<>())
                .put(key, emitter);
        emitter.onCompletion(() -> remove(auctionId, key));
        emitter.onTimeout(() -> remove(auctionId, key));
        emitter.onError(e -> remove(auctionId, key));
        return emitter;
    }

    private void remove(Long auctionId, String key) {
        Map<String, SseEmitter> map = auctionSubscribers.get(auctionId);
        if (map != null) {
            map.remove(key);
            if (map.isEmpty()) auctionSubscribers.remove(auctionId);
        }
    }

    /** Broadcast new highest bid to all subscribers of this auction. */
    public void broadcastHighestBid(Long auctionId, BigDecimal highestBidAmount) {
        Map<String, SseEmitter> map = auctionSubscribers.get(auctionId);
        if (map == null || map.isEmpty()) return;
        String payload = highestBidAmount != null ? highestBidAmount.toPlainString() : "";
        map.forEach((k, emitter) -> {
            try {
                emitter.send(SseEmitter.event().name("highestBid").data(payload));
            } catch (IOException e) {
                log.warn("SSE send failed for auction {}: {}", auctionId, e.getMessage());
                remove(auctionId, k);
            }
        });
    }
}
