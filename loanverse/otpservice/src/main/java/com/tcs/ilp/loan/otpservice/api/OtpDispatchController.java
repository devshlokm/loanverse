package com.tcs.ilp.loan.otpservice.api;

import com.tcs.ilp.loan.otpservice.util.IdentifierUtil;
import com.tcs.ilp.loan.otpservice.ws.OtpWebSocketHandler;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/otp")
public class OtpDispatchController {

    private final OtpWebSocketHandler wsHandler;

    // Optional simple rate-limit: max 5 messages per 60s per recipient
    private final ConcurrentHashMap<String, Window> rate = new ConcurrentHashMap<>();
    private final int max = 5;
    private final long windowMs = 60_000;

    public OtpDispatchController(OtpWebSocketHandler wsHandler) {
        this.wsHandler = wsHandler;
    }

    public record OtpRequest(String to, String otp) {}

    @PostMapping("/dispatch")
    public ResponseEntity<?> dispatch(@RequestBody OtpRequest req) {
        if (req == null || req.to == null || req.otp == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Missing 'to' or 'otp'"));
        }
        if (!IdentifierUtil.isValidRecipient(req.to())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid 'to' format"));
        }
        if (!req.otp().matches("^\\d{4,8}$")) { // adjust length rule as needed
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid 'otp' format"));
        }
        if (!allow(req.to())) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(Map.of("error", "Rate limit exceeded"));
        }

        boolean delivered = wsHandler.sendOtpTo(req.to(), req.otp());
        return ResponseEntity.accepted().body(Map.of(
                "to", req.to(),
                "delivered", delivered,
                "timestamp", Instant.now().toString()
        ));
    }

    private boolean allow(String to) {
        long now = System.currentTimeMillis();
        Window w = rate.computeIfAbsent(to, k -> new Window(now, 0));
        synchronized (w) {
            if (now - w.start >= windowMs) {
                w.start = now;
                w.count = 0;
            }
            if (w.count < max) {
                w.count++;
                return true;
            }
            return false;
        }
    }

    private static class Window {
        long start;
        int count;
        Window(long s, int c) { this.start = s; this.count = c; }
    }
}