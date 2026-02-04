
package com.tcs.ilp.loanverse.controller;

import com.tcs.ilp.loanverse.dto.ApiResponse;
import com.tcs.ilp.loanverse.dto.admin.*;
import com.tcs.ilp.loanverse.service.AdminService;
import com.tcs.ilp.loanverse.service.ConfigService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

// import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@RequestMapping("/admin")
public class AdminController {

	
    private final AdminService adminService;
    private final ConfigService configService;


    // US-28: add_new_user
    @PostMapping("/add-new-user")
    public ResponseEntity<ApiResponse<Map<String, Object>>> addNewUser(@Valid @RequestBody AddNewUserRequest req) {
        Long userId = adminService.addNewUser(req);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(Map.of("user_id", userId), "Created"));
    }

    // US-28: archive_user
    @PostMapping("/archive-user")
    public ResponseEntity<ApiResponse<Void>> archiveUser(@Valid @RequestBody ArchiveUserRequest req) {
        adminService.archiveUser(req);
        return ResponseEntity.ok(ApiResponse.ok(null, "Archived"));
    }

    // US-28: modify_user
    @PutMapping("/modify-user")
    public ResponseEntity<ApiResponse<Void>> modifyUser(@Valid @RequestBody ModifyUserRequest req) {
        adminService.modifyUser(req);
        return ResponseEntity.ok(ApiResponse.ok(null, "User updated"));
    }

    // US-28: get_users
    @GetMapping("/get-users")
    public ResponseEntity<ApiResponse<PageResponse<UserSummary>>> getUsers(@ModelAttribute GetUsersRequest req) {
        var page = adminService.getUsers(req);
        return ResponseEntity.ok(ApiResponse.ok(page, ""));
    }



//    US-29: get_config (GET-friendly for frontend forms)
    @GetMapping(value = "/config", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<com.tcs.ilp.loanverse.dto.admin.GetConfigResponse>> getConfig() {
        var cfg = configService.getConfig();
        var etag = configService.currentEtag();

        var payload = new com.tcs.ilp.loanverse.dto.admin.GetConfigResponse();
        payload.setConfig(cfg);
        payload.setEtag(etag);

        return ResponseEntity.ok()
                .eTag(etag)
                .body(ApiResponse.ok(payload, ""));
    }

    // US-29: update_config (PUT-friendly for frontend forms)
    @PutMapping(value = "/config", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ApiResponse<Void>> updateConfig(
            @Valid @RequestBody com.tcs.ilp.loanverse.dto.admin.UpdateConfigRequest req,
            @RequestHeader(value = "If-Match", required = false) String ifMatchHeader) {

        // Optional optimistic concurrency using ETag
        String serverEtag = configService.currentEtag();
        String clientEtag = (ifMatchHeader != null && !ifMatchHeader.isBlank())
                ? ifMatchHeader
                : req.getIfMatch();

        if (clientEtag != null && !clientEtag.isBlank() && !clientEtag.equals(serverEtag)) {
            // Your ApiException should map to 409
            throw new com.tcs.ilp.loanverse.exception.ApiException(
                    com.tcs.ilp.loanverse.exception.ErrorCode.VALIDATION_ERROR,
                    "Config changed, please refresh and try again"
            );
        }

        configService.updateConfig(req.getConfig());
        return ResponseEntity.ok(ApiResponse.ok(null, "Updated"));
    }


    // US-30: get_logs
    @GetMapping("/get-logs")
    public ResponseEntity<ApiResponse<PageResponse<LogItem>>> getLogs(@ModelAttribute  GetLogsRequest req) {
        var page = adminService.getLogs(req);
        return ResponseEntity.ok(ApiResponse.ok(page, ""));
    }
}
