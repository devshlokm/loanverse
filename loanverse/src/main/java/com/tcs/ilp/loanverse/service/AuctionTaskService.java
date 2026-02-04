
// src/main/java/com/tcs/ilp/loanverse/service/AuctionTaskService.java
package com.tcs.ilp.loanverse.service;


import com.tcs.ilp.loanverse.exception.*;
import com.tcs.ilp.loanverse.repo.AuctionApplicationRepository;
import com.tcs.ilp.loanverse.repo.TaskRepository;
import com.tcs.ilp.loanverse.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class AuctionTaskService {

    private final AuctionApplicationRepository auctionAppRepo;
    private final TaskRepository taskRepo;

    @Transactional(readOnly = true)
    public Map<String, Object> getAuctionTask(Long taskId) {
        Long uid = SecurityUtils.currentUserIdOrThrow();
        var task = taskRepo.findById(taskId).orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Task not found"));
        if (!Objects.equals(task.getUser().getUserId(), uid)) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "Forbidden");
        }
        var aa = auctionAppRepo.findByTaskId(taskId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Auction application not linked to task"));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("task", task);
        out.put("auction_application", aa);
        out.put("auction", aa.getAuction());
        return out;
    }
}
