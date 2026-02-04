
// src/main/java/com/tcs/ilp/loanverse/repo/TaskRepository.java
package com.tcs.ilp.loanverse.repo;

import com.tcs.ilp.loanverse.entity.Task;
import com.tcs.ilp.loanverse.entity.enums.TaskType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TaskRepository extends JpaRepository<Task, Long> {
    Page<Task> findByUser_UserId(Long userId, Pageable pageable);

    @Query("select count(t) from Task t where t.user.userId = :userId and t.status in ('open','in_progress')")
    long countActiveByUser(@Param("userId") Long userId);

    Optional<Task> findByTaskIdAndType(Long taskId, TaskType type);
    long countByUser_UserIdAndTypeAndStatus(Long userId, TaskType type, String status);
}
