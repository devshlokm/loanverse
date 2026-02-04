
// src/main/java/com/tcs/ilp/loanverse/repo/FieldTaskRepository.java
package com.tcs.ilp.loanverse.repo;

import com.tcs.ilp.loanverse.entity.FieldTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FieldTaskRepository extends JpaRepository<FieldTask, Long> {
    Optional<FieldTask> findByTask_TaskId(Long taskId);
}
