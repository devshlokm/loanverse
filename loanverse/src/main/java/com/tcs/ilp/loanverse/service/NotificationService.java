
// src/main/java/com/tcs/ilp/loanverse/service/NotificationService.java
package com.tcs.ilp.loanverse.service;

import com.tcs.ilp.loanverse.dto.noti.MarkReadRequest;
import com.tcs.ilp.loanverse.entity.Notification;
import com.tcs.ilp.loanverse.exception.*;
import com.tcs.ilp.loanverse.repo.NotificationRepository;
import com.tcs.ilp.loanverse.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notiRepo;

    @Transactional(readOnly = true)
    public Page<Notification> getMyNotifications(Pageable pageable) {
        Long uid = SecurityUtils.currentUserIdOrThrow();
        return notiRepo.findByUser_UserIdOrderByTimeStampDesc(uid, pageable);
    }

    @Transactional
    public void markRead(MarkReadRequest req) {
        Long uid = SecurityUtils.currentUserIdOrThrow();
        var noti = notiRepo.findById(req.getNotificationId())
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Notification not found"));
        if (!noti.getUser().getUserId().equals(uid))
            throw new ApiException(ErrorCode.UNAUTHORIZED, "Forbidden");
        noti.setIsRead(true);
        notiRepo.save(noti);
    }
}
