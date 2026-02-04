
// src/main/java/com/tcs/ilp/loanverse/controller/NotificationController.java
package com.tcs.ilp.loanverse.controller;

import com.tcs.ilp.loanverse.dto.ApiResponse;
import com.tcs.ilp.loanverse.dto.common.PageReq;
import com.tcs.ilp.loanverse.dto.noti.MarkReadRequest;
import com.tcs.ilp.loanverse.entity.Notification;
import com.tcs.ilp.loanverse.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/notifications")
@PreAuthorize("isAuthenticated()")
public class NotificationController {

    private final NotificationService svc;

    @PostMapping("/get-notifications")
    public ApiResponse<Page<Notification>> getNotifications(@RequestBody(required = false) PageReq req) {
        Pageable p = PageRequest.of(req!=null?req.getPage():0, req!=null?req.getSize():20);
        return ApiResponse.ok(svc.getMyNotifications(p), "");
    }

    @PostMapping("/mark-notification-read")
    public ApiResponse<Void> markRead(@RequestBody MarkReadRequest req) {
        svc.markRead(req);
        return ApiResponse.ok(null, "OK");
    }
}
