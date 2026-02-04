package com.tcs.ilp.loanverse.repo;
import com.tcs.ilp.loanverse.entity.LogEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

@Transactional("postgresTransactionManager")
public interface LogRepository extends JpaRepository<LogEntry, Long> {

}

