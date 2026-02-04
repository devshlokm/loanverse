package com.tcs.ilp.loanverse.otp.repo;

import com.tcs.ilp.loanverse.otp.entity.OtpRateLimit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;

public interface OtpRateLimitRepository extends JpaRepository<OtpRateLimit, Long> {
    List<OtpRateLimit> findByUserLookupAndActionAndWindowStartAfter(String lookup, String action, OffsetDateTime after);
}
