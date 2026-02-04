package com.tcs.ilp.loanverse.otp.repo;

import com.tcs.ilp.loanverse.otp.entity.OtpEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OtpEventRepository extends JpaRepository<OtpEvent, Long> {
    Optional<OtpEvent> findTopByUserLookupAndActionAndConsumedAtIsNullOrderByCreatedAtDesc(String lookup, String action);
}
