
package com.tcs.ilp.loanverse.service;

import com.tcs.ilp.loanverse.entity.LogEntry;
import com.tcs.ilp.loanverse.entity.User;
import com.tcs.ilp.loanverse.repo.LogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class LogService {
    private final LogRepository logRepository;


    @Transactional("postgresTransactionManager")

    public void log(User user, String action) {

        LogEntry entry = LogEntry.builder()
                .user(user)
                .action(action)
                .timeStamp(OffsetDateTime.now())
                .build();
        logRepository.save(entry);
    }
}
