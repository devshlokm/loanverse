
// src/main/java/com/tcs/ilp/loanverse/service/FieldTaskService.java
package com.tcs.ilp.loanverse.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tcs.ilp.loanverse.dto.bank.FieldTaskResponseRequest;
import com.tcs.ilp.loanverse.dto.bank.FieldTaskResponseDto;
import com.tcs.ilp.loanverse.entity.*;
import com.tcs.ilp.loanverse.entity.enums.LoanType;
import com.tcs.ilp.loanverse.entity.enums.TaskType;
import com.tcs.ilp.loanverse.exception.*;
import com.tcs.ilp.loanverse.repo.*;
import com.tcs.ilp.loanverse.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
//
//@Service
//@RequiredArgsConstructor
//public class FieldTaskService {
//
//    private final FieldTaskRepository fieldTaskRepo;
//    private final LoanApplicationDetailRepository ladRepo;
//    private final IncomeDetailsRepository incomeRepo;
//    private final CollateralRepository collateralRepo;
//
//    // Subtype repos (add if they exist)
//    private final PropertyRepository propertyRepo;
//    private final AutoRepository autoRepo;
//    private final JewelleryRepository jewelleryRepo;
//    private final SecuritiesRepository securitiesRepo;
//
//    private final TaskRepository taskRepo;
//
//    private final ObjectMapper mapper = new ObjectMapper();
//
//    @Transactional(readOnly = true)
//    public FieldTask getFieldTask(Long taskId) {
//        return fieldTaskRepo.findByTask_TaskId(taskId)
//                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Field task not found"));
//    }
////
////    @Transactional
////    public void handleFieldTask(FieldTaskResponseRequest req) {
////        var ft = fieldTaskRepo.findByTask_TaskId(req.getTaskId())
////                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Field task not found"));
////
////        JsonNode root;
////        try { root = mapper.readTree(req.getResponseJson()); }
////        catch (Exception e) { throw new ApiException(ErrorCode.VALIDATION_ERROR, "Invalid JSON"); }
////
////        // Example mapping keys:
////        // { "document_path": "...", "address_proof": "...", "id_proof": "...", "field_check_list": { ... } }
////        String docPath = root.path("document_path").asText(null);
////        if (docPath != null) ft.setDocumentPath(docPath);
////
////        LoanApplicationDetail lad = ladRepo.findById(ft.getLoanApplication().getLoanApplicationId())
////                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Loan application detail not found"));
////
////        if (root.hasNonNull("address_proof")) {
////            lad.setAddressProof(root.get("address_proof").asText());
////        }
////        if (root.hasNonNull("id_proof")) {
////            lad.setIdProof(root.get("id_proof").asText());
////        }
////        if (root.has("field_check_list")) {
////            lad.setFieldCheckList(root.get("field_check_list").toString());
////        }
////
////        // Close field task
////        var task = ft.getTask();
////        task.setStatus("closed");
////        task.setLogs("{\"closed_by\":\"field_officer\"}");
////
////        // Persist
////        fieldTaskRepo.save(ft);
////        ladRepo.save(lad);
////        taskRepo.save(task);
////    }
//
//
//    @Transactional
//    public FieldTaskResponseDto handleFieldTask(FieldTaskResponseRequest req) {
//        var ft = fieldTaskRepo.findByTask_TaskId(req.getTaskId())
//                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Field task not found"));
//
//        JsonNode root;
//        try {
//            root = mapper.readTree(req.getResponseJson());
//        } catch (Exception e) {
//            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Invalid JSON");
//        }
//
//        // optional top-level document path for the task itself
//        String docPath = asTextOrNull(root, "document_path");
//        if (docPath != null) ft.setDocumentPath(toDirectory(docPath));
//
//        // Load LAD (+ related)
//        Long laId = ft.getLoanApplication().getLoanApplicationId();
//        LoanApplicationDetail lad = ladRepo.findById(laId)
//                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Loan application detail not found"));
//
//        // --- 1) Map top-level simple documents to LAD (only if present and non-null) ---
//        // NOTE: For groups, send arrays; for single doc, send a string.
//        if (root.has("address_proof")) lad.setAddressProof(extractDirectoryValue(root.get("address_proof")));
//        if (root.has("id_proof"))      lad.setIdProof(extractDirectoryValue(root.get("id_proof")));
//
//        // --- 2) Map income docs (bank_statement, pay_slip, itr_proof) ---
//        IncomeDetails inc = incomeRepo.findById(laId).orElse(null);
//        if (inc != null) {
//            if (root.has("bank_statement")) inc.setBankStatement(extractDirectoryValue(root.get("bank_statement")));
//            if (root.has("pay_slip"))       inc.setPaySlip(extractDirectoryValue(root.get("pay_slip")));
//            if (root.has("itr_proof"))      inc.setItrProof(extractDirectoryValue(root.get("itr_proof")));
//            incomeRepo.save(inc);
//        }
//
//        // --- 3) Collateral on DB: map collateral-type doc fields if provided ---
//        Collateral collateral = lad.getCollateral(); // you already set collateral on LAD earlier
//        if (collateral != null) {
//            switch (collateral.getCollateralType()) {
//                case property -> {
//                    // property-related docs
//                    if (root.has("property_documents")) {
//                        var p = propertyRepo.findByCollateral_CollateralId(collateral.getCollateralId()).orElse(null);
//                        if (p != null) {
//                            p.setPropertyDocuments(extractDirectoryValue(root.get("property_documents")));
//                            propertyRepo.save(p);
//                        }
//                    }
//                    if (root.has("property_valuation_report"))
//                        collateral.setValuationDocument(extractDirectoryValue(root.get("property_valuation_report")));
//                    if (root.has("noc_document"))
//                        collateral.setNocDocument(extractDirectoryValue(root.get("noc_document")));
//                }
//                break;
//
//                case auto -> {
//                    if (root.has("ownership_document")) {
//                        var a = autoRepo.findByCollateral_CollateralId(collateral.getCollateralId()).orElse(null);
//                        if (a != null) {
//                            a.setOwnershipDocument(extractDirectoryValue(root.get("ownership_document")));
//                            autoRepo.save(a);
//                        }
//                    }
//                    // insurance_copy/vehicle_photos/chassis_engine_photos may not have DB columns; remain in FO checklist only
//                }
//                break;
//
//                case jewellery -> {
//                    if (root.has("documents")) {
//                        var j = jewelleryRepo.findByCollateral_CollateralId(collateral.getCollateralId()).orElse(null);
//                        if (j != null) {
//                            j.setDocuments(extractDirectoryValue(root.get("documents")));
//                            jewelleryRepo.save(j);
//                        }
//                    }
//                }
//                break;
//
//                case securities -> {
//                    if (root.has("ownership_documents")) {
//                        var s = securitiesRepo.findByCollateral_CollateralId(collateral.getCollateralId()).orElse(null);
//                        if (s != null) {
//                            s.setOwnershipDocuments(extractDirectoryValue(root.get("ownership_documents")));
//                            securitiesRepo.save(s);
//                        }
//                    }
//                    // client_master_report/pledge_form/latest_holding_statement/demat_account_statement → checklist only
//                }
//                break;
//            }
//            collateralRepo.save(collateral);
//        }
//
//        // --- 4) Merge the Field Officer checklist (keep only missing items; set provided items to provided values) ---
//        Map<String, String> existingFO = readFoChecklist(lad.getFieldCheckList());
//        Map<String, String> incomingFO = readFoChecklistNode(root.get("field_check_list"));
//
//        // Normalize incoming values to directory level (for arrays or single files)
//        incomingFO.replaceAll((k, v) -> toDirectory(v));
//
//        // Merge strategy:
//        // - If a key is present in incoming: set/overwrite existing with the new value.
//        // - If a key becomes "satisfied" because you also captured it in the DB above and it’s not really needed,
//        //   you can choose to remove it. Here we keep what user supplied for transparency.
//        Map<String, String> merged = new LinkedHashMap<>(existingFO);
//        merged.putAll(incomingFO);
//
//        // Persist the merged checklist
//        try {
//            lad.setFieldCheckList(mapper.writeValueAsString(merged));
//        } catch (Exception e) {
//            throw new ApiException(ErrorCode.SERVER_ERROR, "Failed to write field_check_list JSON");
//        }
//
//        // --- 5) Close field task (as you already did) ---
//        var task = ft.getTask();
//        task.setStatus("closed");
//        task.setLogs("{\"closed_by\":\"field_officer\"}");
//
//        // Persist everything
//        fieldTaskRepo.save(ft);
//        ladRepo.save(lad);
//        taskRepo.save(task);
//
//        // --- 6) Build response with partially-filled checklist back to client ---
//        return FieldTaskResponseDto.builder()
//                .taskId(task.getTaskId())
//                .loanApplicationId(laId)
//                .fieldOfficerChecklist(merged)
//                .message("Field task saved and checklist updated")
//                .build();
//    }
//
//    // ----------------- Helpers -----------------
//
//    private String asTextOrNull(JsonNode root, String field) {
//        JsonNode n = root.get(field);
//        return (n == null || n.isNull()) ? null : n.asText();
//    }
//
//    /**
//     * Accepts:
//     *  - a string path (e.g., 's3://bucket/dir/file.pdf' or 'doc://loan/271/file.png')
//     *  - an array of paths (group) → we take the first, normalize to directory
//     * Returns a directory-like string (remove filename), or null if invalid.
//     */
//    private String extractDirectoryValue(JsonNode node) {
//        if (node == null || node.isNull()) return null;
//
//        if (node.isArray() && node.size() > 0) {
//            for (JsonNode it : node) {
//                if (it.isTextual()) {
//                    String dir = toDirectory(it.asText());
//                    if (dir != null) return dir;
//                }
//            }
//            return null;
//        }
//
//        if (node.isTextual()) {
//            return toDirectory(node.asText());
//        }
//
//        // If object or other shapes are posted, ignore for now.
//        return null;
//    }
//
//    /**
//     * Converts 's3://bucket/dir/file.pdf' -> 's3://bucket/dir'
//     * Converts 'doc://loan/271/file.png' -> 'doc://loan/271'
//     * If no '/' found after scheme, returns original string.
//     */
//    private String toDirectory(String path) {
//        if (path == null || path.isBlank()) return null;
//
//        // Normalize backslashes to slashes
//        String p = path.replace('\\', '/');
//
//        // If ends with '/', assume it's already a directory
//        if (p.endsWith("/")) return p;
//
//        // Trim query/fragment if any
//        int q = p.indexOf('?'); if (q >= 0) p = p.substring(0, q);
//        int h = p.indexOf('#'); if (h >= 0) p = p.substring(0, h);
//
//        // Find last slash
//        int lastSlash = p.lastIndexOf('/');
//        if (lastSlash <= 0) return p; // nothing to trim
//
//        return p.substring(0, lastSlash);
//    }
//
//    @SuppressWarnings("unchecked")
//    private Map<String, String> readFoChecklist(String json) {
//        if (json == null || json.isBlank()) return new LinkedHashMap<>();
//        try {
//            return mapper.readValue(json, new com.fasterxml.jackson.core.type.TypeReference<Map<String,String>>() {});
//        } catch (Exception e) {
//            // If corrupted, start fresh
//            return new LinkedHashMap<>();
//        }
//    }
//
//    private Map<String, String> readFoChecklistNode(JsonNode node) {
//        if (node == null || node.isNull() || !node.isObject()) return new LinkedHashMap<>();
//        Map<String, String> r = new LinkedHashMap<>();
//        node.fields().forEachRemaining(e -> {
//            JsonNode v = e.getValue();
//            String normalized = extractDirectoryValue(v);
//            if (normalized != null) r.put(e.getKey(), normalized);
//        });
//        return r;
//    }
//
//}

@Service
@RequiredArgsConstructor
public class FieldTaskService {

    private final ObjectMapper mapper = new ObjectMapper();

    private final FieldTaskRepository fieldTaskRepo;
    private final LoanApplicationDetailRepository ladRepo;

    private final UserRepository userRepository;
    private final IncomeDetailsRepository incomeRepo;

    // If you don’t have mapped back-references from Collateral to subtypes, keep these:
    private final CollateralRepository collateralRepo;
    private final PropertyRepository propertyRepo;
    private final AutoRepository autoRepo;
    private final JewelleryRepository jewelleryRepo;
    private final SecuritiesRepository securitiesRepo;
    private final TaskRepository taskRepo;
    private final LoanApplicationRepository loanApplicationRepository;
    private final CustomerProfileRepository customerProfileRepository;






    @Transactional(readOnly = true)
    public FieldTaskResponseDto getFieldTask(Long taskId) {
        Long uid = SecurityUtils.currentUserIdOrThrow();
        Task task = taskRepo.findByTaskIdAndType(taskId, TaskType.field_task)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Task not found"));

        if (!Objects.equals(task.getUser().getUserId(), uid)) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "Forbidden");
        }
        FieldTask ft = fieldTaskRepo.findByTask_TaskId(taskId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Field task not found"));

        LoanApplicationDetail lad = ladRepo.findById(ft.getLoanApplication().getLoanApplicationId())
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Loan application detail not found"));
        Map<String,String> foChecklist = parseChecklistToMap(lad.getFieldCheckList());

        LoanApplication la = loanApplicationRepository.findById(lad.getLoanApplicationId())
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Loan application detail not found"));
        User usr = la.getUser();


        CustomerProfile cp = customerProfileRepository.findById(usr.getUserId())
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Loan application detail not found"));



        return FieldTaskResponseDto.builder()
                .taskId(taskId)
                .loanApplicationId(ft.getLoanApplication().getLoanApplicationId())
                .fieldOfficerChecklist(foChecklist)
                .user(cp)
                .message(" ")
                .build();
    }


    private Map<String, String> parseChecklistToMap(String json) {
        if (json == null || json.isBlank()) return Collections.emptyMap();
        try {
            // enforce Map<String,String>, not Map<String,Object>
            return mapper.readValue(
                    json,
                    mapper.getTypeFactory().constructMapType(Map.class, String.class, String.class)
            );
        } catch (Exception e) {
            // convert bad JSON into a 500 or 400 depending on your policy
            throw new ApiException(ErrorCode.SERVER_ERROR, "Invalid field_check_list JSON: " + e.getMessage());
        }
    }


    @Transactional
    public FieldTaskResponseDto handleFieldTask(FieldTaskResponseRequest req) {


        // 1) Load FieldTask → LoanApplication (managed)
        FieldTask ft = fieldTaskRepo.findByTask_TaskId(req.getTaskId())
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Field task not found"));
        Long uid = SecurityUtils.currentUserIdOrThrow();
        Task task = ft.getTask();

        if (!Objects.equals(task.getUser().getUserId(), uid)) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "Forbidden");
        }

        final Long laId = ft.getLoanApplication().getLoanApplicationId();

        // 2) Load LoanApplicationDetail (managed). Lazy relations will load on access.
        LoanApplicationDetail lad = ladRepo.findById(laId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Loan application detail not found"));

        // 3) Parse incoming JSON safely
        JsonNode root;
        try { root = mapper.readTree(req.getResponseJson()); }
        catch (Exception e) { throw new ApiException(ErrorCode.VALIDATION_ERROR, "Invalid JSON"); }

        // Optional top-level path stored on the FieldTask itself
        String taskDocPath = toDirectory(asText(root, "document_path"));
        if (taskDocPath != null) {
            ft.setDocumentPath(taskDocPath);
        }

        // 4) Top-level simple customer docs → LAD (if present and non-null)
        applyIfPresent(root, "address_proof", v -> lad.setAddressProof(toDirectory(v)));
        applyIfPresent(root, "id_proof",      v -> lad.setIdProof(toDirectory(v)));

        // 5) Income docs (if IncomeDetails exists; else create on demand if any provided)
        IncomeDetails inc = incomeRepo.findById(laId).orElse(null);
        boolean anyIncomeDocProvided = hasNode(root, "bank_statement") || hasNode(root, "pay_slip") || hasNode(root, "itr_proof");

        if (inc == null && anyIncomeDocProvided) {
            // Create only if you use @MapsId mapping (like LoanApplicationDetail)
            inc = new IncomeDetails();
            inc.setLoanApplication(lad.getLoanApplication());   // @MapsId propagation
            inc.setLoanApplicationId(laId);                     // if you do NOT use @MapsId, keep this
            // set minimal required business fields or leave nulls; we only attach docs here
            incomeRepo.save(inc); // explicitly save once since it's a new row
        }

        if (inc != null) {
            IncomeDetails finalInc = inc;
            applyIfPresent(root, "bank_statement", v -> finalInc.setBankStatement(toDirectory(v)));
            IncomeDetails finalInc1 = inc;
            applyIfPresent(root, "pay_slip", v -> finalInc1.setPaySlip(toDirectory(v)));
            IncomeDetails finalInc2 = inc;
            applyIfPresent(root, "itr_proof", v -> finalInc2.setItrProof(toDirectory(v)));
            // No need to save(inc); it’s managed. (Except above when creating new)
        }

        // 6) Collateral & subtype-specific docs
        Collateral col = lad.getCollateral(); // ManyToOne; loads lazily in TX
        if (col != null) {
            switch (col.getCollateralType()) {
                case property -> {
                    // Collateral master docs
                    applyIfPresent(root, "property_valuation_report", v -> col.setValuationDocument(toDirectory(v)));
                    applyIfPresent(root, "noc_document", v -> col.setNocDocument(toDirectory(v)));

                    // Subtype PropertyCollateral
                    com.tcs.ilp.loanverse.entity.PropertyCollateral p =
                            propertyRepo.findById(col.getCollateralId()).orElse(null);
                    if (p != null) {
                        applyIfPresent(root, "property_documents", v -> p.setPropertyDocuments(toDirectory(v)));
                        // Persist via dirty-checking
                    }
                    break;
                }


                case auto -> {
                    Auto a = autoRepo.findById(col.getCollateralId()).orElse(null);
                    if (a != null) {
                        applyIfPresent(root, "ownership_document", v -> a.setOwnershipDocument(toDirectory(v)));
                    }
                    // Insurance/photos keys (if present) remain in FO checklist only (no DB column)
                    break;
                }


                case jewellery -> {
                    Jewellery j = jewelleryRepo.findById(col.getCollateralId()).orElse(null);
                    if (j != null) {
                        applyIfPresent(root, "documents", v -> j.setDocuments(toDirectory(v))); // appraisal document
                    }
                    break;
                }


                case securities -> {
                    Securities s = securitiesRepo.findById(col.getCollateralId()).orElse(null);
                    if (s != null) {
                        applyIfPresent(root, "ownership_documents", v -> s.setOwnershipDocuments(toDirectory(v)));
                    }
                    // CMR/pledge/latest_holding_statement/demat_statement → checklist only
                    break;
                }

            }
        }

        // 7) Merge the Field Officer checklist (normalize values to directories)
        Map<String, String> existingFO = readFoChecklist(lad.getFieldCheckList());
        Map<String, String> incomingFO = readFoChecklistNode(root.get("field_check_list"));
        incomingFO.replaceAll((k, v) -> toDirectory(v)); // normalize
        // Optionally: whitelist keys per loan type to avoid arbitrary keys
        Set<String> whitelist = new LinkedHashSet<>(requiredFieldOfficerDocKeys(lad.getLoanType()));
        incomingFO.entrySet().removeIf(e -> !whitelist.contains(e.getKey()));

        Map<String, String> mergedFO = new LinkedHashMap<>(existingFO);
        mergedFO.putAll(incomingFO);

        lad.setFieldCheckList(writeJson(mergedFO)); // JSONB string

        // 8) Close task

        task.setStatus("closed");
        task.setLogs("{\"closed_by\":\"field_officer\"}");

        // 9) No explicit save() needed for lad/col/subtypes/task/ft because:
        // - They were loaded in this @Transactional method (managed)
        // - We only mutated managed entities (JPA dirty-checking will flush)
        // Exception: when we created a *new* IncomeDetails we called save(inc) once.

        return FieldTaskResponseDto.builder()
                .taskId(task.getTaskId())
                .loanApplicationId(laId)
                .fieldOfficerChecklist(mergedFO)
                .message("Field task saved and checklist updated")
                .build();
    }

    // ----------------- Helpers -----------------

    private boolean hasNode(JsonNode root, String field) {
        return root != null && root.has(field) && !root.get(field).isNull();
    }

    private void applyIfPresent(JsonNode root, String field, java.util.function.Consumer<String> setter) {
        if (!hasNode(root, field)) return;
        String dir = extractDirectoryValue(root.get(field));
        if (dir != null) setter.accept(dir);
    }

    private String asText(JsonNode root, String field) {
        return (hasNode(root, field) && root.get(field).isTextual()) ? root.get(field).asText() : null;
    }

    /**
     * Accepts:
     *  - string path ('s3://bucket/dir/file.pdf')
     *  - array of paths (group) → pick first valid, convert to directory
     */
    private String extractDirectoryValue(JsonNode node) {
        if (node == null || node.isNull()) return null;

        if (node.isArray()) {
            for (JsonNode it : node) {
                if (it.isTextual()) {
                    String dir = toDirectory(it.asText());
                    if (dir != null) return dir;
                }
            }
            return null;
        }
        if (node.isTextual()) return toDirectory(node.asText());
        return null;
    }

    /** 's3://b/dir/file.pdf' → 's3://b/dir' ; keeps trailing '/' if already directory */
    private String toDirectory(String path) {
        if (path == null || path.isBlank()) return null;
        String p = path.replace('\\', '/');
        if (p.endsWith("/")) return p;
        int q = p.indexOf('?'); if (q >= 0) p = p.substring(0, q);
        int h = p.indexOf('#'); if (h >= 0) p = p.substring(0, h);
        int last = p.lastIndexOf('/');
        if (last <= 0) return p;
        return p.substring(0, last);
    }

    private Map<String, String> readFoChecklist(String json) {
        if (json == null || json.isBlank()) return new LinkedHashMap<>();
        try {
            return mapper.readValue(json, new com.fasterxml.jackson.core.type.TypeReference<Map<String,String>>() {});
        } catch (Exception e) {
            return new LinkedHashMap<>(); // reset if corrupted
        }
    }

//    private Map<String, String> readFoChecklistNode(JsonNode node) {
//        if (node == null || node.isNull() || !node.isObject()) return new LinkedHashMap<>();
//        Map<String, String> map = new LinkedHashMap<>();
//        node.fields().forEachRemaining(e -> {
//            String v = extractDirectoryValue(e.getValue());
//            if (v != null) map.put(e.getKey(), v);
//        });
//        return map;
//    }

    private Map<String, String> readFoChecklistNode(JsonNode node) {
        if (node == null || node.isNull() || !node.isObject()) return new LinkedHashMap<>();
        Map<String, String> map = new LinkedHashMap<>();
        var names = node.fieldNames(); // not deprecated
        while (names.hasNext()) {
            String k = names.next();
            String v = extractDirectoryValue(node.get(k));
            if (v != null) map.put(k, v);
        }
        return map;
    }



    private String writeJson(Object o) {
        try { return mapper.writeValueAsString(o); }
        catch (Exception e) { throw new ApiException(ErrorCode.SERVER_ERROR, "Checklist serialization failed"); }
    }

    /** Whitelist per loan type (align with your business). */
    private List<String> requiredFieldOfficerDocKeys(LoanType loanType) {
        List<String> common = List.of("address_proof", "id_proof", "bank_statement", "pay_slip", "itr_proof");
        switch (loanType) {
            case home_loan, personal_loan_property -> {
                return concat(common, List.of(
                        "property_documents",
                        "legal_clearance_document",     // optional; stays in checklist only unless you persist it
                        "property_valuation_report",
                        "noc_document"
                ));
            }
            case auto_loan, personal_loan_auto -> {
                return concat(common, List.of(
                        "ownership_document",
                        "insurance_copy",
                        "vehicle_photos",
                        "chassis_engine_photos"
                ));
            }
            case personal_loan_jewellery -> {
                return concat(common, List.of(
                        "documents",
                        "assay_report",
                        "jewellery_photos"
                ));
            }
            case personal_loan_securities -> {
                return concat(common, List.of(
                        "ownership_documents",
                        "client_master_report",
                        "pledge_form",
                        "latest_holding_statement",
                        "demat_account_statement"
                ));
            }
            case personal_loan_no_collateral -> {
                return common;
            }
            default -> {
                return common;
            }
        }
    }

    private List<String> concat(List<String> a, List<String> b) {
        List<String> r = new ArrayList<>(a.size() + b.size());
        r.addAll(a); r.addAll(b);
        return r;
    }
}
