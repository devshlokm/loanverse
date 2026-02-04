
// src/main/java/com/tcs/ilp/loanverse/controller/CustomerController.java
package com.tcs.ilp.loanverse.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.tcs.ilp.loanverse.dto.ApiResponse;
import com.tcs.ilp.loanverse.dto.common.PageReq;
import com.tcs.ilp.loanverse.dto.cust.*;
import com.tcs.ilp.loanverse.entity.TransactionEntry;
import com.tcs.ilp.loanverse.exception.ApiException;
import com.tcs.ilp.loanverse.exception.ErrorCode;
import com.tcs.ilp.loanverse.service.ConfigQueryService;
import com.tcs.ilp.loanverse.service.CustomerLoanService;
import com.tcs.ilp.loanverse.service.CustomerStateService;
import com.tcs.ilp.loanverse.service.LargeObjectService;
import com.tcs.ilp.loanverse.util.JsonPathHelper;
import com.tcs.ilp.loanverse.util.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.*;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;

@RestController
@RequiredArgsConstructor
@Slf4j
@RequestMapping("/cust")
@PreAuthorize("hasRole('CUSTOMER')")
public class CustomerController {

    private final CustomerLoanService svc;
    private final ConfigQueryService configQueryService;
    private final CustomerStateService customerStateService;
    private final LargeObjectService largeObjectService;
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /** Part name -> JSON path in state for injecting OID after file upload */
    private static final Map<String, String> FILE_PART_TO_JSON_PATH = Map.of(
            "address_proof", "documents.addressProof",
            "id_proof", "documents.idProof",
            "itr_proof", "income.itrProof",
            "pay_slip", "income.paySlip",
            "bank_statement", "income.bankStatement",
            "property_documents", "loan.collateral.property.property_documents",
            "ownership_document", "loan.collateral.ownership_document",
            "documents", "loan.collateral.documents",
            "ownership_documents", "loan.collateral.ownership_documents"
    );

    @GetMapping("/get-loan-applications")
    public ApiResponse<Page<LoanApplicationSummary>> getLoanApplications(@RequestBody(required = false) PageReq req) {
        Pageable p = toPageable(req);
        return ApiResponse.ok(svc.getLoanApplications(p), "");
    }

    @GetMapping("/get-loans")
    public ApiResponse<Page<LoanSummary>> getLoans(@RequestBody(required = false) PageReq req) {
        Pageable p = toPageable(req);
        return ApiResponse.ok(svc.getLoans(p), "");
    }

    @GetMapping("/get-user")
    public ApiResponse<UserProfileDto> getUser() {
        return ApiResponse.ok(svc.getUserProfile(), "");
    }

    @PostMapping("/save-loan-application-state")
    public ApiResponse<Long> saveState(@Valid @RequestBody SaveStateRequest req) {
        return ApiResponse.ok(svc.saveState(req), "Saved");
    }

    @PostMapping(value = "/apply-loan", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ApiResponse<Long> applyLoan(@Valid @RequestBody ApplyLoanRequest req) {
        return ApiResponse.ok(svc.applyLoan(req), "Application submitted");
    }

    @PostMapping(value = "/apply-loan", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ApiResponse<Long> applyLoanMultipart(HttpServletRequest request) {
        if (!(request instanceof MultipartHttpServletRequest mreq)) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Multipart request required");
        }
        // stateJson can be a form field (no filename) or a file part; form fields are not in getMultiFileMap()
        String stateJson = mreq.getParameter("stateJson");
        if (stateJson == null || stateJson.isBlank()) {
            MultipartFile part = mreq.getFile("stateJson");
            if (part != null && !part.isEmpty()) {
                try {
                    stateJson = new String(part.getBytes(), java.nio.charset.StandardCharsets.UTF_8);
                } catch (IOException ex) {
                    throw new ApiException(ErrorCode.VALIDATION_ERROR, "Invalid stateJson part");
                }
            }
        }
        Map<String, List<MultipartFile>> filesByName = new HashMap<>();
        for (Map.Entry<String, List<MultipartFile>> e : mreq.getMultiFileMap().entrySet()) {
            String name = e.getKey();
            if (FILE_PART_TO_JSON_PATH.containsKey(name)) {
                filesByName.put(name, e.getValue());
            }
        }
        if (stateJson == null || stateJson.isBlank()) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "stateJson part is required");
        }
        ObjectNode root;
        try {
            root = (ObjectNode) OBJECT_MAPPER.readTree(stateJson);
        } catch (Exception e) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Invalid stateJson: " + e.getMessage());
        }
        for (Map.Entry<String, List<MultipartFile>> e : filesByName.entrySet()) {
            String partName = e.getKey();
            List<MultipartFile> files = e.getValue().stream().filter(f -> !f.isEmpty()).toList();
            if (files.isEmpty()) continue;
            String path = FILE_PART_TO_JSON_PATH.get(partName);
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
            log.info("Uploaded file part '{}' -> OID {} (path {})", partName, oid, path);
            JsonPathHelper.setAtPath(root, path, String.valueOf(oid));
        }
        try {
            stateJson = OBJECT_MAPPER.writeValueAsString(root);
        } catch (Exception ex) {
            throw new ApiException(ErrorCode.SERVER_ERROR, "State serialization failed");
        }
        ApplyLoanRequest req = new ApplyLoanRequest();
        req.setStateJson(stateJson);
        return ApiResponse.ok(svc.applyLoan(req), "Application submitted");
    }

//    @GetMapping("/file/{oid}")
//    public ResponseEntity<InputStream> getFile(@PathVariable("oid") long oid) {
//        Long userId = SecurityUtils.currentUserIdOrThrow();
//        if (!svc.canAccessOid(userId, oid)) {
//            throw new ApiException(ErrorCode.UNAUTHORIZED, "Access denied to this file");
//        }
//        try {
//            InputStream stream = svc.getFileByOid(oid);
//            return ResponseEntity.ok()
//                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
//                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"document-" + oid + "\"")
//                    .body(stream);
//        } catch (IOException e) {
//            throw new ApiException(ErrorCode.NOT_FOUND, "File not found");
//        }
//    }


    @GetMapping("/file/{oid}")
    public ResponseEntity<Resource> getFile(@PathVariable long oid) {
        Long userId = SecurityUtils.currentUserIdOrThrow();
//        if (!svc.canAccessOid(userId, oid)) {
//            throw new ApiException(ErrorCode.UNAUTHORIZED, "Access denied to this file");
//        }
        try {
            InputStream stream = svc.getFileByOid(oid); // should delegate to LargeObjectService.openForRead
            InputStreamResource resource = new InputStreamResource(stream);

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"document-" + oid + "\"")
                    .body(resource);
        } catch (IOException e) {
            // log full stack for diagnosis
            throw new ApiException(ErrorCode.NOT_FOUND, "File not found");
        }
    }

    @GetMapping("/get-kfs-id")
    public ApiResponse<KfsDto> getKfs(@RequestParam("loan_application_id") Long loanApplicationId) {
        return ApiResponse.ok(svc.getKfs(loanApplicationId), "");
    }

    @GetMapping("/get-loan-application-id")
    public ApiResponse<java.util.Map<String,Object>> getLoanAppFull(@RequestParam("loan_application_id") Long id) {
        return ApiResponse.ok(svc.getLoanApplicationFull(id), "");
    }


    @GetMapping("/get-latest-state")
    public ApiResponse<LatestStateResponse> getLatestState() {
        return ApiResponse.ok(customerStateService.getLatestIncompleteStateForCurrentUser(), "");
    }


    @PostMapping("/send-kfs-response-id")
    public ApiResponse<Void> kfsResponse(@RequestParam("loan_application_id") Long id,
                                         @Valid @RequestBody KfsResponseRequest req) {
        svc.handleKfsResponse(id, req.getAccepted());
        return ApiResponse.ok(null, "Processed");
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
                req.setStart(java.time.OffsetDateTime.parse(start));
            } catch (Exception ignored) { /* leave null */ }
        }
        if (end != null && !end.isBlank()) {
            try {
                req.setEnd(java.time.OffsetDateTime.parse(end));
            } catch (Exception ignored) { /* leave null */ }
        }
        return ApiResponse.ok(svc.getAccountStatement(req), "");
    }

    @GetMapping("/get-loan-id")
    public ApiResponse<LoanDetailsDto> getLoan(@RequestParam("loan_id") Long loanId) {
        return ApiResponse.ok(svc.getLoanDetails(loanId), "");
    }


    @GetMapping("/get-validations")
    public ApiResponse<GetValidationsResponse> getValidations(@RequestParam("loan_type") String loanType) {
        LoanValidationsDto validations = configQueryService.getValidations(loanType);
        GetValidationsResponse resp = new GetValidationsResponse();
        resp.setLoanType(loanType);
        resp.setValidations(validations);
        return ApiResponse.ok(resp, "");
    }


    private Pageable toPageable(PageReq req) {
        if (req == null) return PageRequest.of(0,20);
        Sort sort = Sort.unsorted();
        if (req.getSort()!=null && req.getSort().contains(",")) {
            String[] p = req.getSort().split(",");
            sort = Sort.by("desc".equalsIgnoreCase(p[1]) ? Sort.Direction.DESC : Sort.Direction.ASC, p[0]);
        }
        return PageRequest.of(req.getPage(), req.getSize(), sort);
    }
}
