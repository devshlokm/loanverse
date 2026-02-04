
// src/main/java/com/tcs/ilp/loanverse/controller/BankController.java
package com.tcs.ilp.loanverse.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.tcs.ilp.loanverse.dto.ApiResponse;
import com.tcs.ilp.loanverse.dto.bank.*;
import com.tcs.ilp.loanverse.dto.cust.AccountStatementRequest;
import com.tcs.ilp.loanverse.entity.*;
import com.tcs.ilp.loanverse.exception.ApiException;
import com.tcs.ilp.loanverse.exception.ErrorCode;
import com.tcs.ilp.loanverse.service.*;
import com.tcs.ilp.loanverse.util.JsonPathHelper;
import com.tcs.ilp.loanverse.util.SecurityUtils;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import com.tcs.ilp.loanverse.dto.cust.LoanDetailsDto;

import java.io.IOException;
import java.math.BigDecimal;
import java.io.InputStream;
import java.time.OffsetDateTime;
import java.util.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/bank")
@PreAuthorize("!hasRole('CUSTOMER')") // block customers
public class BankController {

    private final BankLoanService bankLoanSvc;
    private final CustomerLoanService custSvc;
    private final CustomerLoanService svc;
    private final BankLoanQueryService loanQuerySvc;
    private final BankAnalyticsService analyticsSvc;
    private final CollateralQueryService collateralQuerySvc;
    private final CollateralAdminService collateralAdminSvc;
    private final FieldTaskService fieldTaskService;
    private final AuctionTaskService auctionTaskService;
    private final LargeObjectService largeObjectService;

    /** Part name -> JSON path in field task responseJson for injecting file OID */
    private static final Map<String, String> FIELD_TASK_FILE_PART_TO_JSON_PATH = Map.ofEntries(
            Map.entry("address_proof", "address_proof"),
            Map.entry("id_proof", "id_proof"),
            Map.entry("bank_statement", "bank_statement"),
            Map.entry("pay_slip", "pay_slip"),
            Map.entry("itr_proof", "itr_proof"),
            Map.entry("property_documents", "property_documents"),
            Map.entry("property_valuation_report", "property_valuation_report"),
            Map.entry("noc_document", "noc_document"),
            Map.entry("ownership_document", "ownership_document"),
            Map.entry("documents", "documents"),
            Map.entry("ownership_documents", "ownership_documents")
    );
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();


    @GetMapping("/get-tasks")
    public ApiResponse<Page<Task>> getTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Long uid = SecurityUtils.currentUserIdOrThrow();
        Pageable p = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "dueDate"));
        return ApiResponse.ok(bankLoanSvc.getTasks(uid, p), "");
    }

    @GetMapping("/get-task")
    public ApiResponse<Task> getTask(@RequestParam("task_id") Long taskId) {
        return ApiResponse.ok(bankLoanSvc.getTask(taskId), "");
    }

    @PostMapping("/assign-field-task")
    public ApiResponse<Void> assignFieldTask(@RequestBody AssignFieldTaskRequest req) {
        bankLoanSvc.assignFieldTask(req);
        return ApiResponse.ok(null, "Assigned");
    }

    @GetMapping("/get-loan-task")
    public ApiResponse<Map<String,Object>> getLoanTask(@RequestParam("task_id") Long taskId) {
        return ApiResponse.ok(bankLoanSvc.getLoanTask(taskId), "");
    }

    @PostMapping("/loan-application-response")
    public ApiResponse<Void> loanApplicationResponse(@RequestBody LoanApplicationDecisionRequest req) {
        bankLoanSvc.loanApplicationDecision(req);
        return ApiResponse.ok(null, "Updated");
    }


    @GetMapping("/get-account-statement-id")
    public ApiResponse<Page<TransactionEntry>> accountStatement(
            @RequestParam("loan_id") Long loanId,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String end) {
        AccountStatementRequest req = new AccountStatementRequest();
        req.setLoanId(loanId);
        req.setPage(page);
        req.setSize(size);
        if (start != null && !start.isBlank()) {
            try {
                req.setStart(OffsetDateTime.parse(start));
            } catch (Exception ignored) { /* leave null */ }
        }
        if (end != null && !end.isBlank()) {
            try {
                req.setEnd(OffsetDateTime.parse(end));
            } catch (Exception ignored) { /* leave null */ }
        }
        return ApiResponse.ok(custSvc.getAccountStatement(req), "");
    }

    // ---- NEW: repayment health ----
    @GetMapping("/get-repayment-health-data")
    public ApiResponse<Page<Loan>> getRepaymentHealth(@RequestBody RepaymentHealthFilterRequest req) {
        return ApiResponse.ok(loanQuerySvc.getRepaymentHealth(req), "");
    }

    // ---- NEW: bank loans with filters (query params for GET) ----
    @GetMapping("/get-loan-data")
    public ApiResponse<Page<Loan>> getLoans(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long branchId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(required = false) BigDecimal minOutstanding,
            @RequestParam(required = false) BigDecimal maxOutstanding,
            @RequestParam(required = false) Double ltvMin,
            @RequestParam(required = false) Double ltvMax,
            @RequestParam(defaultValue = "0") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(defaultValue = "createdAt,desc") String sort) {
        LoanFilterRequest req = new LoanFilterRequest();
        req.setUserId(userId);
        req.setBranchId(branchId);
        if (status != null && !status.isBlank()) {
            try {
                req.setStatus(parseLoanStatus(status));
            } catch (Exception ignored) { /* leave null */ }
        }
        if (from != null && !from.isBlank()) {
            try {
                req.setFrom(OffsetDateTime.parse(from));
            } catch (Exception ignored) { /* leave null */ }
        }
        if (to != null && !to.isBlank()) {
            try {
                req.setTo(OffsetDateTime.parse(to));
            } catch (Exception ignored) { /* leave null */ }
        }
        req.setMinOutstanding(minOutstanding);
        req.setMaxOutstanding(maxOutstanding);
        req.setLtvMin(ltvMin);
        req.setLtvMax(ltvMax);
        req.setPage(page);
        req.setSize(size);
        req.setSort(sort);
        return ApiResponse.ok(loanQuerySvc.getLoans(req), "");
    }

    private static com.tcs.ilp.loanverse.entity.enums.LoanStatusType parseLoanStatus(String s) {
        if ("month_delay_1".equalsIgnoreCase(s)) return com.tcs.ilp.loanverse.entity.enums.LoanStatusType._1_month_delay;
        if ("month_delay_2".equalsIgnoreCase(s)) return com.tcs.ilp.loanverse.entity.enums.LoanStatusType._2_month_delay;
        return com.tcs.ilp.loanverse.entity.enums.LoanStatusType.valueOf(s);
    }

    // ---- NEW: bank loan id (reuse customer service) ----
    @GetMapping("/get-loan-id")
    public ApiResponse<LoanDetailsDto> getLoanById(@RequestParam("loan_id") Long loanId) {
        return ApiResponse.ok(custSvc.getLoanDetails(loanId), "");
    }

    // ---- NEW: loan KPIs ----
    @GetMapping("/get-loan-kpi")
    public ApiResponse<LoanKpiResponse> getLoanKpi(@RequestBody LoanKpiRequest req) {
        return ApiResponse.ok(analyticsSvc.getLoanKpis(req), "");
    }

    // ---- NEW: management KPIs ----
    @GetMapping("/get-management-kpi")
    public ApiResponse<ManagementKpiResponse> getManagementKpi() {
        return ApiResponse.ok(analyticsSvc.getManagementKpis(), "");
    }

    // ---- NEW: performance data (time series) ----
    @GetMapping("/get-peformance-data")
    public ApiResponse<List<PerformanceSeriesPoint>> getPerformance(@RequestBody PerformanceDataRequest req) {
        return ApiResponse.ok(analyticsSvc.getPerformanceData(req), "");
    }

    // ---- NEW: collateral data with filters ----
    @GetMapping("/get-collateral-data")
    public ApiResponse<Page<Collateral>> getCollateralData(@ModelAttribute CollateralFilterRequest req) {
        return ApiResponse.ok(collateralQuerySvc.getCollaterals(req), "");
    }

    // ---- NEW: collateral KPIs ----
    @GetMapping("/get-collateral-kpi")
    public ApiResponse<CollateralKpiResponse> getCollateralKpi() {
        return ApiResponse.ok(analyticsSvc.getCollateralKpis(), "");
    }

    // ---- NEW: issue NOC ----
    @PostMapping("/issue-noc/{id}")
    public ApiResponse<Void> issueNoc(@PathVariable("id") Long collateralId) {
        collateralAdminSvc.issueNoc(collateralId);
        return ApiResponse.ok(null, "NOC issued");
    }

    // ---- NEW: get field task ----
    @GetMapping("/get-field-task")
    public ApiResponse<FieldTaskResponseDto> getFieldTask(@RequestParam("task_id") Long taskId) {
        return ApiResponse.ok(fieldTaskService.getFieldTask(taskId), "");
    }

    // ---- NEW: field task response ----
//    @PostMapping("/field-task-response")
//    public ApiResponse<Void> handleFieldTask(@RequestBody FieldTaskResponseRequest req) {
//        fieldTaskService.handleFieldTask(req);
//        return ApiResponse.ok(null, "Saved");
//    }
    @PostMapping(value = "/field-task-response", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<FieldTaskResponseDto> handleFieldTask(@RequestBody FieldTaskResponseRequest req) {
        FieldTaskResponseDto dto = fieldTaskService.handleFieldTask(req);
        return ApiResponse.ok(dto, "Saved");
    }

    @PostMapping(value = "/field-task-response", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<FieldTaskResponseDto> handleFieldTaskMultipart(HttpServletRequest request) {
        if (!(request instanceof MultipartHttpServletRequest mreq)) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Multipart request required");
        }
        String responseJson = mreq.getParameter("responseJson");
        if (responseJson == null || responseJson.isBlank()) {
            MultipartFile part = mreq.getFile("responseJson");
            if (part != null && !part.isEmpty()) {
                try {
                    responseJson = new String(part.getBytes(), java.nio.charset.StandardCharsets.UTF_8);
                } catch (IOException ex) {
                    throw new ApiException(ErrorCode.VALIDATION_ERROR, "Invalid responseJson part");
                }
            }
        }
        if (responseJson == null || responseJson.isBlank()) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "responseJson is required");
        }
        ObjectNode root;
        try {
            root = (ObjectNode) OBJECT_MAPPER.readTree(responseJson);
        } catch (Exception e) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Invalid responseJson: " + e.getMessage());
        }
        for (Map.Entry<String, List<MultipartFile>> e : mreq.getMultiFileMap().entrySet()) {
            String partName = e.getKey();
            if ("responseJson".equals(partName)) continue;
            if (!FIELD_TASK_FILE_PART_TO_JSON_PATH.containsKey(partName)) continue;
            List<MultipartFile> files = e.getValue().stream().filter(f -> !f.isEmpty()).toList();
            if (files.isEmpty()) continue;
            String path = FIELD_TASK_FILE_PART_TO_JSON_PATH.get(partName);
            long oid;
            try {
                if (files.size() == 1) {
                    oid = largeObjectService.createFromStream(files.get(0).getInputStream());
                } else {
                    List<LargeObjectService.ZipEntrySpec> entries = new ArrayList<>();
                    for (int i = 0; i < files.size(); i++) {
                        MultipartFile f = files.get(i);
                        String fileName = f.getOriginalFilename() != null ? f.getOriginalFilename() : partName + "_" + i;
                        entries.add(new LargeObjectService.ZipEntrySpec(fileName, f.getBytes()));
                    }
                    oid = largeObjectService.createFromMultipleFiles(entries);
                }
            } catch (IOException ex) {
                throw new ApiException(ErrorCode.SERVER_ERROR, "File upload failed: " + ex.getMessage());
            }
            JsonPathHelper.setAtPath(root, path, String.valueOf(oid));
        }
        try {
            responseJson = OBJECT_MAPPER.writeValueAsString(root);
        } catch (Exception ex) {
            throw new ApiException(ErrorCode.SERVER_ERROR, "Response serialization failed");
        }
        String taskIdParam = mreq.getParameter("taskId");
        if (taskIdParam == null && root.has("taskId")) taskIdParam = root.get("taskId").asText();
        if (taskIdParam == null || taskIdParam.isBlank()) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "taskId is required");
        }
        FieldTaskResponseRequest req = new FieldTaskResponseRequest();
        req.setTaskId(Long.valueOf(taskIdParam));
        req.setResponseJson(responseJson);
        FieldTaskResponseDto dto = fieldTaskService.handleFieldTask(req);
        return ApiResponse.ok(dto, "Saved");
    }



    @GetMapping("/file/{oid}")

    public ResponseEntity<Resource> getFile(@PathVariable long oid) {
        Long userId = SecurityUtils.currentUserIdOrThrow();
//        if (!svc.canAccessOid(userId, oid)) {
//            throw new ApiException(ErrorCode.UNAUTHORIZED, "Access denied to this file");
//        }

        try {
            InputStream stream = svc.getFileByOid(oid);
            InputStreamResource resource = new InputStreamResource(stream);

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"document-" + oid + ".pdf\"")
                    .body(resource);

        } catch (IOException e) {
            throw new ApiException(ErrorCode.NOT_FOUND, "File not found");
        }
    }


    // ---- NEW: auction task detail ----
    @GetMapping("/get-auction-task")
    public ApiResponse<Map<String, Object>> getAuctionTask(@RequestParam("task_id") Long taskId) {
        return ApiResponse.ok(auctionTaskService.getAuctionTask(taskId), "");
    }

}
