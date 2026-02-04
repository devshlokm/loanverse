//package com.tcs.ilp.loanverse.service;
//
//
//import com.tcs.ilp.loanverse.otp.entity.OtpEvent;
//import com.tcs.ilp.loanverse.otp.entity.OtpRateLimit;
//import com.tcs.ilp.loanverse.exception.*;
//import com.tcs.ilp.loanverse.otp.repo.OtpEventRepository;
//import com.tcs.ilp.loanverse.otp.repo.OtpRateLimitRepository;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.*;
//import java.util.*;
//
//@Service @RequiredArgsConstructor @Slf4j @Transactional("h2TransactionManager")
//public class OtpService {
//    private final OtpEventRepository otpRepo;
//    private final OtpRateLimitRepository rateRepo;
//    private final PasswordEncoder encoder;
//
//    @Value("${app.otp.length}") private int length;
//    @Value("${app.otp.ttl-seconds}") private long ttlSeconds;
//    @Value("${app.otp.max-per-15m}") private int maxPer15m;
//
//    // MVP: minimal in-memory mapping sessionId -> lookups (to satisfy requirement "keyed by email/phone and session id")
//    private final Map<String, Set<String>> sessionLookups = new HashMap<>();
//
//    @Transactional("h2TransactionManager")
//    public void sendOtp(String sessionId, String userLookup, String action, String channel) {
//        enforceRateLimit(userLookup, action);
//        var otp = generateNumeric(length);
//        var evt = OtpEvent.builder()
//                .userLookup(userLookup).action(action).channel(channel)
//                .otpHash(encoder.encode(otp))
//                .createdAt(OffsetDateTime.now())
//                .expiresAt(OffsetDateTime.now().plusSeconds(ttlSeconds))
//                .build();
//        otpRepo.save(evt);
//        sessionLookups.computeIfAbsent(sessionId, k -> new HashSet<>()).add(userLookup);
//        // TODO: integrate email/SMS provider
//        log.info("OTP sent via {} to {} (masked).", channel, mask(userLookup));
//    }
//
//    @Transactional("h2TransactionManager")
//    public void verifyOtpOrThrow(String sessionId, String userLookup, String action, String otpPlain) {
//        // Optional constraint to ensure OTP matches the same session’s lookup
//        if (!sessionLookups.getOrDefault(sessionId, Set.of()).contains(userLookup)) {
//            throw new ApiException(ErrorCode.INVALID_OTP, "No OTP initiated for this session");
//        }
//        var evt = otpRepo.findTopByUserLookupAndActionAndConsumedAtIsNullOrderByCreatedAtDesc(userLookup, action)
//                .orElseThrow(() -> new ApiException(ErrorCode.INVALID_OTP, "Invalid OTP"));
//        if (OffsetDateTime.now().isAfter(evt.getExpiresAt()))
//            throw new ApiException(ErrorCode.OTP_EXPIRED, "OTP expired");
//        if (!encoder.matches(otpPlain, evt.getOtpHash()))
//            throw new ApiException(ErrorCode.INVALID_OTP, "Invalid OTP");
//        evt.setConsumedAt(OffsetDateTime.now());
//        otpRepo.save(evt);
//    }
//
//    private void enforceRateLimit(String lookup, String action) {
//        var windowStart = OffsetDateTime.now().minusMinutes(15);
//        var windows = rateRepo.findByUserLookupAndActionAndWindowStartAfter(lookup, action, windowStart.minusMinutes(1));
//        int sum = windows.stream().mapToInt(OtpRateLimit::getCount).sum();
//        if (sum >= maxPer15m) throw new ApiException(ErrorCode.OTP_LIMIT_EXCEEDED, "Too many OTP requests");
//        var current = windows.stream().max(Comparator.comparing(OtpRateLimit::getWindowStart)).orElse(null);
//        if (current == null || current.getWindowStart().isBefore(OffsetDateTime.now().minusMinutes(1))) {
//            current = OtpRateLimit.builder().userLookup(lookup).action(action).windowStart(OffsetDateTime.now()).count(0).build();
//        }
//        current.setCount(current.getCount()+1);
//        rateRepo.save(current);
//    }
//
//    private static String generateNumeric(int len) {
//        var rnd = new Random(); var sb = new StringBuilder();
//        for (int i=0;i<len;i++) sb.append(rnd.nextInt(10));
//        return sb.toString();
//    }
//
//    private static String mask(String lookup) {
//        if (lookup.contains("@")) {
//            int at = lookup.indexOf('@');
//            if (at <= 1) return "***" + lookup.substring(at);
//            return lookup.charAt(0) + "***" + lookup.substring(at);
//        } else if (lookup.length() >= 4) {
//            return "******" + lookup.substring(lookup.length()-4);
//        }
//        return "***";
//    }
//}


package com.tcs.ilp.loanverse.service;

import com.tcs.ilp.loanverse.exception.ApiException;
import com.tcs.ilp.loanverse.exception.ErrorCode;
import com.tcs.ilp.loanverse.otp.entity.OtpEvent;
import com.tcs.ilp.loanverse.otp.entity.OtpRateLimit;
import com.tcs.ilp.loanverse.otp.repo.OtpEventRepository;
import com.tcs.ilp.loanverse.otp.repo.OtpRateLimitRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional("h2TransactionManager")
public class OtpService {

    // === Injected dependencies must be final for @RequiredArgsConstructor ===
    private final OtpEventRepository otpRepo;
    private final OtpRateLimitRepository rateRepo;
    private final PasswordEncoder encoder;

    @Value("${app.otp.length}") private int length;
    @Value("${app.otp.ttl-seconds}") private long ttlSeconds;
    @Value("${app.otp.max-per-15m}") private int maxPer15m;

    // MVP: keep sessionId -> lookups, but make it thread-safe for a singleton service
    private final Map<String, Set<String>> sessionLookups = new ConcurrentHashMap<>();



    @Transactional("h2TransactionManager")
    public void sendOtp(String sessionId, String userLookup, String action, String channel) {
        enforceRateLimit(userLookup, action);

        var otp = generateNumeric(length);

        var evt = OtpEvent.builder()
                .userLookup(userLookup).action(action).channel(channel)
                .otpHash(encoder.encode(otp))
                .createdAt(OffsetDateTime.now())
                .expiresAt(OffsetDateTime.now().plusSeconds(ttlSeconds))
                .build();
        otpRepo.save(evt);

        sessionLookups
                .computeIfAbsent(sessionId, k -> ConcurrentHashMap.newKeySet())
                .add(userLookup);

        // TODO: integrate email/SMS provider and send the OTP securely
        log.info("OTP {} sent via {} to {} (masked).", otp, channel, mask(userLookup));

        log.info("SEND: lookup='{}', action='{}'", userLookup, action);


    }

    @Transactional("h2TransactionManager")
    public void verifyOtpOrThrow(String sessionId, String userLookup, String action, String otpPlain) {
        // Optional: ensure the same session initiated the OTP for this lookup
        if (!sessionLookups.getOrDefault(sessionId, Set.of()).contains(userLookup)) {
            throw new ApiException(ErrorCode.INVALID_OTP, "No OTP initiated for this session");
        }

        log.info("VERIFY: lookup='{}', action='{}'", userLookup, action);

        var evt = otpRepo
                .findTopByUserLookupAndActionAndConsumedAtIsNullOrderByCreatedAtDesc(userLookup, action)
                .orElseThrow(() -> new ApiException(ErrorCode.INVALID_OTP, "Invalid OTP Not Sent"));

        if (OffsetDateTime.now().isAfter(evt.getExpiresAt())) {
            throw new ApiException(ErrorCode.OTP_EXPIRED, "OTP expired");
        }

        if (!encoder.matches(otpPlain, evt.getOtpHash())) {
            throw new ApiException(ErrorCode.INVALID_OTP, "Invalid OTP");
        }

        evt.setConsumedAt(OffsetDateTime.now());
        otpRepo.save(evt);
    }

    private void enforceRateLimit(String lookup, String action) {
        var windowStart15m = OffsetDateTime.now().minusMinutes(15);

        // Pull all windows after 15m ago (no extra -1 minute)
        var windows = rateRepo.findByUserLookupAndActionAndWindowStartAfter(
                lookup, action, windowStart15m);

        int sum = windows.stream().mapToInt(OtpRateLimit::getCount).sum();
        if (sum >= maxPer15m) {
            throw new ApiException(ErrorCode.OTP_LIMIT_EXCEEDED, "Too many OTP requests");
        }

        var current = windows.stream()
                .max(Comparator.comparing(OtpRateLimit::getWindowStart))
                .orElse(null);

        // Create or roll window; simplistic 1-minute window
        if (current == null || current.getWindowStart().isBefore(OffsetDateTime.now().minusMinutes(1))) {
            current = OtpRateLimit.builder()
                    .userLookup(lookup)
                    .action(action)
                    .windowStart(OffsetDateTime.now())
                    .count(0)
                    .build();
        }

        current.setCount(current.getCount() + 1);
        rateRepo.save(current);
    }

    private static final Random SECURE_RND = new java.security.SecureRandom();

    private static String generateNumeric(int len) {
        var sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) sb.append(SECURE_RND.nextInt(10));
        return sb.toString();
    }

    private static String mask(String lookup) {
        if (lookup == null || lookup.isEmpty()) return "***";
        if (lookup.contains("@")) {
            int at = lookup.indexOf('@');
            if (at <= 1) return "***" + lookup.substring(at);
            return lookup.charAt(0) + "***" + lookup.substring(at);
        } else if (lookup.length() >= 4) {
            return "******" + lookup.substring(lookup.length() - 4);
        }
        return "***";
    }
}
