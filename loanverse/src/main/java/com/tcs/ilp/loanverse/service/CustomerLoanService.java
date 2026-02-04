
// src/main/java/com/tcs/ilp/loanverse/service/CustomerLoanService.java
package com.tcs.ilp.loanverse.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.tcs.ilp.loanverse.dto.apply.PropertyCollateral;
import com.tcs.ilp.loanverse.dto.cust.*;
import com.tcs.ilp.loanverse.dto.apply.*;
import com.tcs.ilp.loanverse.entity.*;
import com.tcs.ilp.loanverse.entity.enums.*;
import com.tcs.ilp.loanverse.exception.*;
import com.tcs.ilp.loanverse.repo.*;
import com.tcs.ilp.loanverse.util.SecurityUtils;
import lombok.RequiredArgsConstructor;

import java.io.InputStream;
import java.io.IOException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerLoanService {
    private final LoanApplicationRepository loanApplicationRepo;
    private final LoanApplicationDetailRepository ladRepo;
    private final IncomeDetailsRepository incomeRepo;
    private final LoanRepository loanRepo;
    private final TransactionEntryRepository txRepo;
    private final UserRepository userRepo;
    private final KfsRepository kfsRepo;
    private final BranchRepository branchRepo;
    private final BankEmployeeRepository bankEmpRepo;
    private final TaskRepository taskRepo;
    private final ConfigService configService; // already exists
    private final CustomerProfileRepository customerProfileRepo;
    private final CollateralRepository collateralRepo;

    private final PropertyRepository propertyRepo;
    private final AutoRepository autoRepo;
    private final JewelleryRepository jewelleryRepo;
    private final SecuritiesRepository securitiesRepo;
    private final AddressRepository addressRepo;
    private final ConfigValidationService configValidationService;
    private final LargeObjectService largeObjectService;

    // -------- get loan applications (summary) --------
    @Transactional(readOnly = true)
    public Page<LoanApplicationSummary> getLoanApplications(Pageable pageable) {
        Long uid = SecurityUtils.currentUserIdOrThrow();
        var page = loanApplicationRepo.findByUser_UserId(uid, pageable);
        var summaries = page.map(la -> {
            var detail = ladRepo.findById(la.getLoanApplicationId()).orElse(null);
            return LoanApplicationSummary.builder()
                    .loanApplicationId(la.getLoanApplicationId())
                    .status(la.getStatus())
                    .state(la.getState())
                    .createdAt(la.getCreatedAt())
                    .loanType(detail != null ? detail.getLoanType() : null)
                    .loanAmount(detail != null ? detail.getLoanAmount() : null)
                    .loanTenure(detail != null ? detail.getLoanTenure() : null)
                    .build();
        });
        return summaries;
    }

    // -------- get loans of current user --------
    @Transactional(readOnly = true)
    public Page<LoanSummary> getLoans(Pageable pageable) {
        Long uid = SecurityUtils.currentUserIdOrThrow();
        return loanRepo.findByUser_UserId(uid, pageable).map(l ->
                LoanSummary.builder()
                        .loanId(l.getLoanId())
                        .totalOutstanding(l.getTotalOutstanding())
                        .totalLimit(l.getTotalLimit())
                        .currentInterestRate(l.getCurrentInterestRate())
                        .status(l.getStatus())
                        .createdAt(l.getCreatedAt())
                        .ltvRatio(l.getLtvRatio())
                        .build()
        );
    }



    // -------- get user + profile --------

    // src/main/java/com/tcs/ilp/loanverse/service/CustomerLoanService.java
// Add field:


    // Replace getUserProfile():
    @Transactional(readOnly = true)
    public UserProfileDto getUserProfile() {
        Long uid = com.tcs.ilp.loanverse.util.SecurityUtils.currentUserIdOrThrow();
        var user = userRepo.findById(uid).orElseThrow(() ->
                new ApiException(ErrorCode.NOT_FOUND, "User not found"));
        var cp = customerProfileRepo.findById(uid)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Profile not found"));
        var addr = cp.getAddress();

        return UserProfileDto.builder()
                .userId(uid)
                .firstName(user.getFirstName())
                .middleName(user.getMiddleName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .dateOfBirth(cp.getDateOfBirth())
                .pan(cp.getPan())
                .aadhar(cp.getAadhar())
                .addressLine1(addr != null ? addr.getAddressLine1() : null)
                .addressLine2(addr != null ? addr.getAddressLine2() : null)
                .pincode(addr != null ? addr.getPincode() : null)
                .city(addr != null ? addr.getCity() : null)
                .state(addr != null ? addr.getState() : null)
                .build();
    }


    // -------- save state (create if missing) --------
    @Transactional
    public Long saveState(SaveStateRequest req) {
        Long uid = SecurityUtils.currentUserIdOrThrow();
        LoanApplication la;

        if (req.getLoanApplicationId() != null) {
            // UPDATE path: keep as-is (no validation on edit as per your instruction)
            la = loanApplicationRepo.findById(req.getLoanApplicationId())
                    .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Loan application not found"));
            if (!Objects.equals(la.getUser().getUserId(), uid))
                throw new ApiException(ErrorCode.UNAUTHORIZED, "Forbidden");
            la.setState(req.getStateJson());
            la.setUpdatedAt(OffsetDateTime.now());
            loanApplicationRepo.save(la);
            return la.getLoanApplicationId();
        }

        // CREATE path: validate against config + profile before saving
        var user = userRepo.findById(uid)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found"));
        var cp = customerProfileRepo.findById(uid)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Profile not found"));

        // Extract inputs needed for validation from the inbound stateJson
//        ValidationInputs vin = extractValidationInputsForSave(req.getLoanType());

        // Run config validation (age from profile, others from stateJson)
        var vr = configValidationService.validate(
                req.getLoanType(),
                cp.getDateOfBirth()
        );

        if (!vr.isValid()) {
            StringBuilder sb = new StringBuilder("Validation failed: ");
            for (var e : vr.getErrors()) {
                sb.append('[').append(e.getCode())
                        .append(" value=").append(e.getValue())
                        .append(" limit=").append(e.getLimit()).append("] ");
            }
            throw new ApiException(ErrorCode.VALIDATION_ERROR, sb.toString().trim());
        }

        // Passed validation -> create new incomplete application
        la = LoanApplication.builder()
                .user(user)
                .createdAt(OffsetDateTime.now())
                .status(LoanApplicationStatus.incomplete)
                .state(req.getStateJson())
                .build();

        loanApplicationRepo.save(la);
        return la.getLoanApplicationId();
    }

    // --- Helpers for parsing stateJson ---

    private static final List<String> AMOUNT_PATHS = java.util.List.of(
            "loan.loan_amount", "loan.loanAmount", "loan_amount", "loanAmount"
    );
    private static final List<String> TENURE_PATHS = java.util.List.of(
            "loan.loan_tenure", "loan.loanTenure", "loan.loan_tenure_months",
            "loan_tenure", "loanTenure", "loan_tenure_months"
    );
    private static final List<String> MORATORIUM_PATHS = java.util.List.of(
            "loan.moratorium_months", "moratorium_months", "moratoriumMonths"
    );

    // Collateral valuation per loan type (just the valuation number)
    private static final List<String> PROP_VAL_PATHS = java.util.List.of(
            "loan.collateral.valuation", "loan.property.collateral.valuation", "collateral.valuation"
    );
    private static final List<String> AUTO_VAL_PATHS = java.util.List.of(
            "loan.collateral.valuation", "loan.auto.collateral.valuation", "collateral.valuation"
    );
    private static final List<String> JEWEL_VAL_PATHS = java.util.List.of(
            "loan.collateral.valuation", "loan.jewellery.collateral.valuation", "collateral.valuation"
    );
    private static final List<String> SEC_VAL_PATHS = java.util.List.of(
            "loan.collateral.valuation", "loan.securities.collateral.valuation", "collateral.valuation"
    );

    private ValidationInputs extractValidationInputsForSave(String stateJson, String loanType) {
        try {
            JsonNode root = om.readTree(stateJson);
            if (root == null || !root.isObject()) {
                throw new ApiException(ErrorCode.VALIDATION_ERROR, "stateJson must be a JSON object");
            }

            java.math.BigDecimal amount = readBigDecimalByPaths(root, AMOUNT_PATHS);
            Integer tenure = readIntegerByPaths(root, TENURE_PATHS);
            Integer moratorium = readIntegerByPaths(root, MORATORIUM_PATHS);
            java.math.BigDecimal collVal = null;

            switch (loanType) {
                case "home_loan":
                case "personal_loan_property":
                    collVal = readBigDecimalByPaths(root, PROP_VAL_PATHS);
                    break;
                case "auto_loan":
                case "personal_loan_auto":
                    collVal = readBigDecimalByPaths(root, AUTO_VAL_PATHS);
                    break;
                case "personal_loan_jewellery":
                    collVal = readBigDecimalByPaths(root, JEWEL_VAL_PATHS);
                    break;
                case "personal_loan_securities":
                    collVal = readBigDecimalByPaths(root, SEC_VAL_PATHS);
                    break;
                case "personal_loan_no_collateral":
                    collVal = null;
                    break;
                default:
                    // Unknown type -> let downstream validation handle collateral_required if any
                    collVal = readBigDecimalByPaths(root, java.util.List.of("loan.collateral.valuation", "collateral.valuation"));
            }

            return new ValidationInputs(amount, tenure, moratorium, collVal);
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Invalid stateJson: " + e.getMessage());
        }
    }



    private java.math.BigDecimal readBigDecimalByPaths(JsonNode root, java.util.List<String> dotPaths) {
        for (String p : dotPaths) {
            JsonNode n = findByDotPath(root, p);
            if (n != null && !n.isNull()) {
                if (n.isNumber()) return new java.math.BigDecimal(n.asText());
                if (n.isTextual()) {
                    try { return new java.math.BigDecimal(n.asText().trim()); } catch (Exception ignored) {}
                }
            }
        }
        return null;
    }

    private Integer readIntegerByPaths(JsonNode root, java.util.List<String> dotPaths) {
        for (String p : dotPaths) {
            JsonNode n = findByDotPath(root, p);
            if (n != null && !n.isNull()) {
                if (n.isInt() || n.isLong() || n.isNumber()) return n.asInt();
                if (n.isTextual()) {
                    try { return Integer.parseInt(n.asText().trim()); } catch (Exception ignored) {}
                }
            }
        }
        return null;
    }

    private JsonNode findByDotPath(JsonNode root, String dotPath) {
        String[] parts = dotPath.split("\\.");
        JsonNode cur = root;
        for (String k : parts) {
            if (cur == null) return null;
            cur = cur.get(k);
        }
        return cur;
    }

    private static final class ValidationInputs {
        final java.math.BigDecimal loanAmount;
        final Integer tenureMonths;
        final Integer moratoriumMonths;
        final java.math.BigDecimal collateralValuation;

        ValidationInputs(java.math.BigDecimal loanAmount, Integer tenureMonths, Integer moratoriumMonths, java.math.BigDecimal collateralValuation) {
            this.loanAmount = loanAmount;
            this.tenureMonths = tenureMonths;
            this.moratoriumMonths = moratoriumMonths;
            this.collateralValuation = collateralValuation;
        }
    }

    // -------- apply loan (validate state, create detail+task, assign LO by pincode) --------
//    @Transactional
//    public Long applyLoan(ApplyLoanRequest req) {
//        Long uid = SecurityUtils.currentUserIdOrThrow();
//        var user = userRepo.findById(uid).orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found"));
//        var cp = customerProfileRepo.findById(uid).orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Profile not found"));
//        if (cp == null || cp.getAddress() == null)
//            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Profile/address incomplete");
//
//        String pin = cp.getAddress().getPincode();
//        var branch = branchRepo.findByServiceablePincode(pin)
//                .orElseThrow(() -> new ApiException(ErrorCode.VALIDATION_ERROR, "No branch serves pincode"));
//
//        // TODO validate stateJson thoroughly (loan type, amount, tenure, docs, etc.)
//        // Here: parse minimal fields from state JSON (skipped for brevity; store raw string)
//
//        // Create application
//        var la = LoanApplication.builder()
//                .user(user)
//                .createdAt(OffsetDateTime.now())
//                .status(LoanApplicationStatus.under_review_loan_officer)
//                .state(req.getStateJson())
//                .build();
//        loanApplicationRepo.save(la);
//
//        // Derive detail (in real impl parse from stateJson)
//        var detail = LoanApplicationDetail.builder()
//                .loanApplication(la)
//                .loanType(LoanType.personal_loan_no_collateral)
//                .branch(branch)
//                .termsAndCondition(Boolean.TRUE)
//                .loanAmount(new BigDecimal("100000"))
//                .loanTenure(24)
//                .build();
//        ladRepo.save(detail);
//
//        // Assign LO with least load
//        Long loUserId = bankEmpRepo.findLeastLoadedLoanOfficer(branch.getBranchId())
//                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "No loan officer in branch"));
//
//        var loUser = userRepo.findById(loUserId)
//                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Officer not found"));
//
//        // Create Task for LO
//        var task = Task.builder()
//                .type(TaskType.loan_application)
//                .dueDate(OffsetDateTime.now().plusDays(2))
//                .user(loUser)
//                .logs("{\"assigned_by\":\"system\"}")
//                .status("open")
//                .build();
//        taskRepo.save(task);
//
//        detail.setTask(task);
//        ladRepo.save(detail);
//
//        return la.getLoanApplicationId();
//    }




    private final ObjectMapper om = new ObjectMapper();

    @Transactional
    public Long applyLoan(ApplyLoanRequest req) {
        Long uid = SecurityUtils.currentUserIdOrThrow();

        var user = userRepo.findById(uid)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found"));
        var cp = customerProfileRepo.findById(uid)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Profile not found"));
        if (cp.getAddress() == null)
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Profile/address incomplete");

        // Branch from user's residential pincode
        String pin = cp.getAddress().getPincode();
        var branch = branchRepo.findByServiceablePincode(pin)
                .orElseThrow(() -> new ApiException(ErrorCode.VALIDATION_ERROR, "No branch serves pincode"));

        // 1) Parse stateJson into our typed envelope

        ApplyLoanRequestV2 dto = parseEnvelope(req.getStateJson());

        // 2) Resolve or create loan application
        LoanApplication la = resolveLoanApplication(dto.getLoanApplicationId(), uid, user, req.getStateJson());

        // 3) Based on loan type, create collateral if needed (master + subtype)
        Long collateralId = maybeCreateCollateralForLoan(la, branch, dto.getLoan(), user);


        // 4) Upsert loan_application_detail (branch, loan type, tenure, amount, doc refs, collateral_id)
        upsertLoanDetail(la, branch, dto.getLoan(), dto.getDocuments(), collateralId);

        // 5) Upsert income_details (with optional employer address row)
        upsertIncome(la, dto.getIncome(), dto.getEmployerAddress());

        // 6) Assign LO task
        assignLoanOfficerTask(la, branch);

        return la.getLoanApplicationId();
    }

    // ----------------- Parsing & Validation -----------------
    private ApplyLoanRequestV2 parseEnvelope(String stateJson) {
        try {
            var root = om.readTree(stateJson);
            if (root == null || !root.isObject())
                throw new ApiException(ErrorCode.VALIDATION_ERROR, "stateJson must be a JSON object");
            return om.treeToValue(root, ApplyLoanRequestV2.class);
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Invalid stateJson: " + e.getMessage());
        }
    }

    // ----------------- Application resolution -----------------
    private LoanApplication resolveLoanApplication(Long requestedAppId, Long uid, User user, String stateJson) {
        LoanApplication la;
        if (requestedAppId != null) {
            la = loanApplicationRepo.findById(requestedAppId)
                    .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Loan application not found"));
            if (!Objects.equals(la.getUser().getUserId(), uid))
                throw new ApiException(ErrorCode.UNAUTHORIZED, "Forbidden");

            la.setStatus(LoanApplicationStatus.under_review_loan_officer);
            la.setUpdatedAt(OffsetDateTime.now());
            la.setState(stateJson);
            loanApplicationRepo.save(la);

        } else {
            la = (LoanApplication) loanApplicationRepo.findTopByUser_UserIdAndStatusOrderByCreatedAtDesc(
                    uid, LoanApplicationStatus.incomplete
            ).orElse(null);

            if (la == null) {
                la = LoanApplication.builder()
                        .user(user)
                        .createdAt(OffsetDateTime.now())
                        .status(LoanApplicationStatus.under_review_loan_officer)
                        .state(stateJson)
                        .build();
            } else {
                la.setStatus(LoanApplicationStatus.under_review_loan_officer);
                la.setUpdatedAt(OffsetDateTime.now());
                la.setState(stateJson);
            }
            loanApplicationRepo.save(la);
        }
        return la;
    }

    // ----------------- Collateral creation -----------------
    private Long maybeCreateCollateralForLoan(LoanApplication la, Branch branch, LoanSpec loan, User user) {
        String lt = loan.getLoanType();
        if ("personal_loan_no_collateral".equals(lt)) return null;


        // Build and save collateral master row
        Collateral collateral = switch (lt) {
            case "home_loan", "personal_loan_property" -> {
                var pc = extractPropertyCollateral(loan);
                if (pc == null) throw new ApiException(ErrorCode.VALIDATION_ERROR, "Property collateral is required for " + lt);
                yield buildCollateral(user, branch, CollateralType.property, pc.getValuation());
            }
            case "auto_loan", "personal_loan_auto" -> {
                var ac = extractAutoCollateral(loan);
                if (ac == null) throw new ApiException(ErrorCode.VALIDATION_ERROR, "Auto collateral is required for " + lt);
                yield buildCollateral(user, branch, CollateralType.auto, ac.getValuation());
            }
            case "personal_loan_jewellery" -> {
                var jc = extractJewelleryCollateral(loan);
                if (jc == null) throw new ApiException(ErrorCode.VALIDATION_ERROR, "Jewellery collateral is required for " + lt);
                yield buildCollateral(user, branch, CollateralType.jewellery, jc.getValuation());
            }
            case "personal_loan_securities" -> {
                var sc = extractSecuritiesCollateral(loan);
                if (sc == null) throw new ApiException(ErrorCode.VALIDATION_ERROR, "Securities collateral is required for " + lt);
                yield buildCollateral(user, branch, CollateralType.securities, sc.getValuation());
            }
            default -> throw new ApiException(ErrorCode.VALIDATION_ERROR, "Unsupported loanType: " + lt);
        };
        collateralRepo.save(collateral);

        // Save subtype row
        switch (collateral.getCollateralType()) {
            case property -> createPropertySubtype(collateral, extractPropertyCollateral(loan));
            case auto -> {
                var ac = extractAutoCollateral(loan);
                if (ac != null) createAutoSubtype(collateral, ac);
            }
            case jewellery -> {
                var jc = extractJewelleryCollateral(loan);
                if (jc != null) createJewellerySubtype(collateral, jc);
            }
            case securities -> {
                var sc = extractSecuritiesCollateral(loan);
                if (sc != null) createSecuritiesSubtype(collateral, sc);
            }
        }
        return collateral.getCollateralId();
    }

    private PropertyCollateral extractPropertyCollateral(LoanSpec loan) {
        if (loan instanceof HomeLoan h) return h.getCollateral();
        if (loan instanceof PersonalPropertyLoan p) return p.getCollateral();
        throw new ApiException(ErrorCode.VALIDATION_ERROR, "Property collateral required for loanType: " + loan.getLoanType());
    }

    private AutoCollateral extractAutoCollateral(LoanSpec loan) {
        if (loan instanceof AutoLoan a) return a.getCollateral();
        if (loan instanceof PersonalAutoLoan p) return p.getCollateral();
        throw new ApiException(ErrorCode.VALIDATION_ERROR, "Auto collateral required for loanType: " + loan.getLoanType());
    }

    private JewelleryCollateral extractJewelleryCollateral(LoanSpec loan) {
        if (loan instanceof PersonalJewelleryLoan j) return j.getCollateral();
        throw new ApiException(ErrorCode.VALIDATION_ERROR, "Jewellery collateral required for loanType: " + loan.getLoanType());
    }

    private SecuritiesCollateral extractSecuritiesCollateral(LoanSpec loan) {
        if (loan instanceof PersonalSecuritiesLoan s) return s.getCollateral();
        throw new ApiException(ErrorCode.VALIDATION_ERROR, "Securities collateral required for loanType: " + loan.getLoanType());
    }

    private Collateral buildCollateral(User user, Branch branch, CollateralType ct, BigDecimal valuation) {
        return Collateral.builder()
                .user(user)
                .status(CollateralStatus.under_review)
                .collateralType(ct)
                .valuation(valuation)
                .updatedLast(null)
                .createdAt(OffsetDateTime.now())
                .branch(branch)
                .valuationDocument(null)
                .nocDocument(null)
                .loan(null)
                .rate(null)
                .unit(null)
                .build();
    }

    private void createPropertySubtype(Collateral collateral, PropertyCollateral pc) {
        var pa = pc.getProperty().getAddress();
        Address a = new Address();
        a.setAddressLine1(pa.getAddressLine1());
        a.setAddressLine2(pa.getAddressLine2());
        a.setPincode(pa.getPincode());
        a.setCity(pa.getCity());
        a.setState(pa.getState());
        addressRepo.save(a);

        com.tcs.ilp.loanverse.entity.PropertyCollateral p = new com.tcs.ilp.loanverse.entity.PropertyCollateral();
        p.setCollateral(collateral);
        p.setAddress(a);
        p.setArea(pc.getProperty().getArea());
        p.setLegalClearance(pc.getProperty().getLegal_clearance());
        p.setPropertyDocuments(pc.getProperty().getProperty_documents());
        propertyRepo.save(p);
    }

    private void createAutoSubtype(Collateral collateral, AutoCollateral ac) {
        Auto a = new Auto();
        a.setCollateral(collateral);
        a.setType(AutoType.valueOf(ac.getType())); // 4wheeler/2wheeler
        a.setMake(ac.getMake());
        a.setModel(ac.getModel());
        a.setPurchaseYear(ac.getPurchase_year().shortValue());
        a.setOwnershipDocument(ac.getOwnership_document());
        autoRepo.save(a);
    }

    private void createJewellerySubtype(Collateral collateral, JewelleryCollateral jc) {
        Jewellery j = new Jewellery();
        j.setCollateral(collateral);
        j.setType(JewelleryType.valueOf(jc.getType())); // gold/silver
        j.setWeight(jc.getWeight());
        j.setPurity(jc.getPurity());
        j.setDocuments(jc.getDocuments());
        jewelleryRepo.save(j);
    }

    private void createSecuritiesSubtype(Collateral collateral, SecuritiesCollateral sc) {
        Securities s = new Securities();
        s.setCollateral(collateral);
        s.setType(SecuritiesType.valueOf(sc.getType())); // share/bond/MF
        s.setIsin(sc.getIsin());
        s.setQuantity(sc.getQuantity());
        s.setDematAccountNumber(sc.getDemat_account_number());
        s.setOwnershipDocuments(sc.getOwnership_documents());
        securitiesRepo.save(s);
    }

    private java.math.BigDecimal getProposedCollateralValuation(LoanSpec loan) {
        String lt = loan.getLoanType();
        if ("personal_loan_no_collateral".equals(lt)) return null;

        switch (lt) {
            case "home_loan": {
                if (loan instanceof HomeLoan h && h.getCollateral() != null) return h.getCollateral().getValuation();
                break;
            }
            case "personal_loan_property": {
                if (loan instanceof PersonalPropertyLoan p && p.getCollateral() != null) return p.getCollateral().getValuation();
                break;
            }
            case "auto_loan": {
                if (loan instanceof AutoLoan a && a.getCollateral() != null) return a.getCollateral().getValuation();
                break;
            }
            case "personal_loan_auto": {
                if (loan instanceof PersonalAutoLoan a && a.getCollateral() != null) return a.getCollateral().getValuation();
                break;
            }
            case "personal_loan_jewellery": {
                if (loan instanceof PersonalJewelleryLoan j && j.getCollateral() != null) return j.getCollateral().getValuation();
                break;
            }
            case "personal_loan_securities": {
                if (loan instanceof PersonalSecuritiesLoan s && s.getCollateral() != null) return s.getCollateral().getValuation();
                break;
            }
            default:
                return null;
        }
        return null;
    }

    private void upsertLoanDetail(LoanApplication la,
                                  Branch branch,
                                  LoanSpec loan,
                                  ApplyLoanRequestV2.DocumentSpec docs,
                                  Long collateralId) {

        // 0) Gather inputs for validation
        var cp = customerProfileRepo.findById(la.getUser().getUserId())
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Profile not found"));

        java.math.BigDecimal collateralValuation = null;
        if (collateralId != null) {
            collateralValuation = Optional.ofNullable(collateralRepo.findById(collateralId).orElse(null))
                    .map(Collateral::getValuation)
                    .orElse(null);
        }
        if (collateralValuation == null) {
            collateralValuation = getProposedCollateralValuation(loan);
        }

        Integer moratoriumMonths = 0;

        var vr = configValidationService.validate(
                loan.getLoanType(),
                loan.getLoanAmount(),
                loan.getLoanTenure(),
                moratoriumMonths,
                collateralValuation,
                cp.getDateOfBirth()
        );
        if (!vr.isValid()) {
            StringBuilder sb = new StringBuilder("Validation failed: ");
            vr.getErrors().forEach(e -> sb.append('[')
                    .append(e.getCode())
                    .append(" value=").append(e.getValue())
                    .append(" limit=").append(e.getLimit())
                    .append("] "));
            throw new ApiException(ErrorCode.VALIDATION_ERROR, sb.toString().trim());
        }

        // 1) Proceed with upsert after validation passes
        LoanApplicationDetail detail = ladRepo.findById(la.getLoanApplicationId()).orElse(null);

        LoanType newLoanType = LoanType.valueOf(loan.getLoanType());
        boolean isNew = (detail == null);

        if (isNew) {
            detail = new LoanApplicationDetail();
            detail.setLoanApplication(la); // @MapsId
            detail.setLoanType(newLoanType);
            detail.setBranch(branch);
            detail.setTermsAndCondition(loan.getTermsAndCondition());
            detail.setLoanAmount(loan.getLoanAmount());
            detail.setLoanTenure(loan.getLoanTenure());

            try {
                var loChecklist = buildLoanOfficerChecklist(loan);
                var foChecklist = buildFieldOfficerChecklist(loan);
                detail.setLoanOfficerCheckList(om.writeValueAsString(loChecklist));
                detail.setFieldCheckList(om.writeValueAsString(foChecklist));
            } catch (Exception e) {
                throw new ApiException(ErrorCode.SERVER_ERROR, "Checklist template init failed: " + e.getMessage());
            }

        } else {
            LoanType oldType = detail.getLoanType();

            detail.setLoanType(newLoanType);
            detail.setBranch(branch);
            detail.setTermsAndCondition(loan.getTermsAndCondition());
            detail.setLoanAmount(loan.getLoanAmount());
            detail.setLoanTenure(loan.getLoanTenure());

            if (oldType != newLoanType) {
                try {
                    var loChecklist = buildLoanOfficerChecklist(loan);
                    var foChecklist = buildFieldOfficerChecklist(loan);
                    detail.setLoanOfficerCheckList(om.writeValueAsString(loChecklist));
                    detail.setFieldCheckList(om.writeValueAsString(foChecklist));
                } catch (Exception e) {
                    throw new ApiException(ErrorCode.SERVER_ERROR, "Checklist template regen failed: " + e.getMessage());
                }
            }
        }

        if (docs != null) {
            detail.setAddressProof(docs.getAddressProof());
            detail.setIdProof(docs.getIdProof());
        }

        if (collateralId != null) {
            var col = collateralRepo.getReferenceById(collateralId);
            detail.setCollateral(col);
        } else if ("personal_loan_no_collateral".equals(loan.getLoanType())) {
            // ensure collateral is cleared if switching from collateralised to unsecured during edit
            detail.setCollateral(null);
        }

        ladRepo.save(detail);
    }

    private static List<String> concat(List<String> a, List<String> b) {
        List<String> r = new ArrayList<>(a.size() + b.size());
        r.addAll(a);
        r.addAll(b);
        return r;
    }


    private void upsertIncome(LoanApplication la, IncomeSpec income, EmployerAddressSpec empAddrSpec) {
        Address empAddr = null;
        if (empAddrSpec != null && empAddrSpec.getAddressLine1() != null) {
            empAddr = new Address();
            empAddr.setAddressLine1(empAddrSpec.getAddressLine1());
            empAddr.setAddressLine2(empAddrSpec.getAddressLine2());
            empAddr.setPincode(empAddrSpec.getPincode());
            empAddr.setCity(empAddrSpec.getCity());
            empAddr.setState(empAddrSpec.getState());
            addressRepo.save(empAddr);
        }

        IncomeDetails inc = incomeRepo.findById(la.getLoanApplicationId()).orElse(null);
        if (inc == null) {
            inc = new IncomeDetails();
            inc.setLoanApplication(la); // 🔥 CRITICAL for @MapsId. Do NOT set id manually here.
        }

        inc.setSalariedOrSelfEmployed(EmploymentType.valueOf(income.getEmploymentType()));
        inc.setCompanyName(income.getCompanyName());
        inc.setGrossAnnualIncome(income.getGrossAnnualIncome());
        inc.setAddress(empAddr);
        inc.setDesignation(income.getDesignation());
        inc.setGstNumber(income.getGstNumber());
        inc.setAccountNo(income.getAccountNo());
        inc.setIfsc(income.getIfsc());
        inc.setItrProof(income.getItrProof());
        inc.setPaySlip(income.getPaySlip());
        inc.setBankStatement(income.getBankStatement());

        // Optional guard:
        // log.debug("Saving IncomeDetails pk={}, parentId={}", inc.getLoanApplicationId(), la.getLoanApplicationId());

        incomeRepo.save(inc);
    }

    // ----------------- Task assignment -----------------
    private void assignLoanOfficerTask(LoanApplication la, Branch branch) {
        Long loUserId = bankEmpRepo.findLeastLoadedLoanOfficer(branch.getBranchId())
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "No loan officer in branch"));

        var loUser = userRepo.findById(loUserId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Officer not found"));

        ObjectNode logNode = om.createObjectNode()
                .put("assigned_by", "system")
                .put("event", "loan_application_submit");

        var task = Task.builder()
                .type(TaskType.loan_application)
                .dueDate(OffsetDateTime.now().plusDays(2))
                .user(loUser)
                .logs(logNode.toString()) // JSONB
                .status("open")
                .build();

        taskRepo.save(task);

        // link task to detail
        var detail = ladRepo.findById(la.getLoanApplicationId())
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Detail not found"));
        detail.setTask(task);
        ladRepo.save(detail);
    }



    private Map<String, Boolean> buildLoanOfficerChecklist(LoanSpec loan) {
        String lt = loan.getLoanType();
        Map<String, Boolean> m = new LinkedHashMap<>();

        // ---- Common checks for all loan types ----
        m.put("kyc_verified", false);
        m.put("income_verified", false);
        m.put("bank_statement_verified", false);
        m.put("credit_bureau_ok", false);
        m.put("fraud_check_ok", false);

        // ---- Collateral / type-specific ----
        switch (lt) {
            case "home_loan":
            case "personal_loan_property":
                m.put("property_address_verified", false);
                m.put("legal_clearance_verified", false);
                m.put("property_documents_verified", false);
                m.put("property_valuation_verified", false);
                m.put("noc_received", false);
                break;

            case "auto_loan":
            case "personal_loan_auto":
                m.put("rc_verified", false);
                m.put("insurance_validated", false);
                m.put("vehicle_valuation_verified", false);
                break;

            case "personal_loan_jewellery":
                m.put("assay_report_verified", false);
                m.put("purity_verified", false);
                m.put("jewellery_valuation_verified", false);
                break;

            case "personal_loan_securities":
                m.put("isin_verified", false);
                m.put("holdings_verified", false);
                break;

            case "personal_loan_no_collateral":
                // No extra collateral checks
                break;

            default:
                // leave as common
                break;
        }
        return m;
    }

    private Map<String, String> buildFieldOfficerChecklist(LoanSpec loan) {
        String lt = loan.getLoanType();
        Map<String, String> m = new LinkedHashMap<>();

        // ---- Common customer docs for all loan types ----
        m.put("address_proof", "");
        m.put("id_proof", "");
        m.put("bank_statement", "");
        m.put("pay_slip", "");
        m.put("itr_proof", "");
        // optionally keep a place for employer address proof if field team collects it
//        m.put("employer_address_proof", "");

        // ---- Collateral / type-specific docs ----
        switch (lt) {
            case "home_loan":
            case "personal_loan_property":
                // Matches your DTO/Entity naming wherever possible
                m.put("property_documents", "");            // from PropertyCollateral.property.property_documents
                m.put("legal_clearance_document", "");      // supporting proof for legal_clearance true/false
                m.put("property_photos", "");
                m.put("property_valuation_report", "");     // valuation doc
                m.put("noc_document", "");                  // collateral NOC if applicable
                break;

            case "auto_loan":
            case "personal_loan_auto":
                m.put("ownership_document", "");            // RC
                m.put("insurance_copy", "");
                m.put("vehicle_photos", "");
                m.put("chassis_engine_photos", "");
                break;

            case "personal_loan_jewellery":
                m.put("documents", "");                     // appraisal receipt (DTO has 'documents')
                m.put("assay_report", "");
                m.put("jewellery_photos", "");
                break;

            case "personal_loan_securities":
                m.put("demat_account_statement", "");       // holding statement
                m.put("client_master_report", "");          // CMR
                m.put("pledge_form", "");
                m.put("ownership_documents", "");           // DTO has 'ownership_documents'
                m.put("latest_holding_statement", "");
                break;

            case "personal_loan_no_collateral":
                // Nothing extra
                break;

            default:
                // leave as common
                break;
        }
        return m;
    }



    // -------- get KFS by application --------
    @Transactional(readOnly = true)
    public KfsDto getKfs(Long loanApplicationId) {
        Long uid = SecurityUtils.currentUserIdOrThrow();
        LoanApplication la;
        if (loanApplicationId != null) {
            la = loanApplicationRepo.findById(loanApplicationId)
                    .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Loan application not found"));
            if (!Objects.equals(la.getUser().getUserId(), uid)) {
                throw new ApiException(ErrorCode.UNAUTHORIZED, "Forbidden");
            }
        }

        var kfs = kfsRepo.findByLoanApplication_LoanApplicationId(loanApplicationId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "KFS not found"));
        return KfsDto.builder()
                .loanApplicationId(kfs.getLoanApplication().getLoanApplicationId())
                .loanAmount(kfs.getLoanAmount())
                .loanTenure(kfs.getLoanTenure())
                .loanInterestRate(kfs.getLoanInterestRate())
                .repaymentSchedule(kfs.getRepaymentSchedule())
                .monthlyEmi(kfs.getMonthlyEmi())
                .build();

    }

    // -------- get full loan application (la + detail + income) --------
    @Transactional(readOnly = true)
    public Map<String, Object> getLoanApplicationFull(Long loanApplicationId) {
        Long uid = SecurityUtils.currentUserIdOrThrow();
        var la = loanApplicationRepo.findById(loanApplicationId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Loan application not found"));
        if (!Objects.equals(la.getUser().getUserId(), uid)) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "Forbidden");
        }
        var detail = ladRepo.findById(loanApplicationId).orElse(null);
        var income = incomeRepo.findById(loanApplicationId).orElse(null);

        var out = new LinkedHashMap<String, Object>();
        out.put("loan_application", la);
        out.put("detail", detail);
        out.put("income", income);
        return out;
    }

    // -------- KFS response (accept -> create loan & set disbursed) --------
    @Transactional
    public void handleKfsResponse(Long loanApplicationId, boolean accepted) {
        Long uid = SecurityUtils.currentUserIdOrThrow();
        var la = loanApplicationRepo.findById(loanApplicationId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Loan application not found"));
        if (!Objects.equals(la.getUser().getUserId(), uid)) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "Forbidden");
        }
        var kfs = kfsRepo.findByLoanApplication_LoanApplicationId(loanApplicationId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "KFS not found"));

        if (!accepted) {
            la.setStatus(LoanApplicationStatus.rejected);
            loanApplicationRepo.save(la);
            return;
        }

        var detail = ladRepo.findById(loanApplicationId).orElse(null);
        Collateral col = null;

        if (detail != null) {
            col = detail.getCollateral();

        }

        // Create loan account
        Loan loan = Loan.builder()
                .user(la.getUser())
                .currentInterestRate(kfs.getLoanInterestRate())
                .totalOutstanding(kfs.getLoanAmount()) // at disbursal
                .totalLimit(kfs.getLoanAmount())
                .status(LoanStatusType.normal)
                .branch( ladRepo.findById(loanApplicationId).map(LoanApplicationDetail::getBranch).orElse(null) )
                .createdAt(OffsetDateTime.now())
                .ltvRatio(col==null?null:(kfs.getLoanAmount().divide(col.getValuation(), 2, RoundingMode.HALF_UP)).doubleValue())
                .build();
        loanRepo.save(loan);

        TransactionEntry tx = TransactionEntry.builder().loan(loan)
                .amount(kfs.getLoanAmount())
                .type(TransactionType.debit)
                .description("Loan Disbursal")
                .timeStamp(OffsetDateTime.now())
                .build();
        txRepo.save(tx);



        // Update loan app detail with loan id and status=disbursed
        if (detail != null) {
            detail.setLoan(loan);


            ladRepo.save(detail);
        }
        if(col!=null){
            col.setStatus(CollateralStatus.active);
            col.setLoan(loan);
            collateralRepo.save(col);
        }



        la.setStatus(LoanApplicationStatus.disbursed);
        loanApplicationRepo.save(la);

    }

    // -------- account statement with paging --------
    @Transactional(readOnly = true)
    public Page<TransactionEntry> getAccountStatement(AccountStatementRequest req) {
        return txRepo.findAccountStatement(req.getLoanId(), req.getStart(), req.getEnd(),
                PageRequest.of(req.getPage(), req.getSize()));
    }

    // -------- loan details aggregates --------
    @Transactional(readOnly = true)
    public LoanDetailsDto getLoanDetails(Long loanId) {
        var loan = loanRepo.findById(loanId).orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Loan not found"));
        // naive aggregates (can be optimized)
        var txPage = txRepo.findAccountStatement(loanId, null, null, PageRequest.of(0, Integer.MAX_VALUE));
        BigDecimal credits = BigDecimal.ZERO, debits = BigDecimal.ZERO;
        for (var t : txPage) {
            if (t.getType() == TransactionType.credit) credits = credits.add(t.getAmount());
            else debits = debits.add(t.getAmount());
        }
        BigDecimal monthlyEmi = kfsRepo.findByLoanApplication_LoanApplicationId(
                ladRepo.findByLoanApplication_LoanApplicationId(loanId).map(Legacy -> loanId).orElse(null)
        ).map(Kfs::getMonthlyEmi).orElse(BigDecimal.ZERO);

        return LoanDetailsDto.builder()
                .loanId(loan.getLoanId())
                .totalOutstanding(loan.getTotalOutstanding())
                .totalLimit(loan.getTotalLimit())
                .currentInterestRate(loan.getCurrentInterestRate())
                .status(loan.getStatus())
                .monthlyEmi(monthlyEmi)
                .totalCredits(credits)
                .totalDebits(debits)
                .build();
    }

    // -------- file by OID: check ownership and return stream --------
    @Transactional(readOnly = true)
    public boolean canAccessOid(Long userId, long oid) {
        String oidStr = String.valueOf(oid);
        var appIds = loanApplicationRepo.findByUser_UserId(userId, Pageable.unpaged()).getContent()
                .stream().map(LoanApplication::getLoanApplicationId).toList();
        for (Long appId : appIds) {
            var lad = ladRepo.findById(appId).orElse(null);
            if (lad != null && (oidStr.equals(lad.getAddressProof()) || oidStr.equals(lad.getIdProof()))) return true;
            var inc = incomeRepo.findById(appId).orElse(null);
            if (inc != null && (oidStr.equals(inc.getItrProof()) || oidStr.equals(inc.getPaySlip()) || oidStr.equals(inc.getBankStatement()))) return true;
        }
        for (Collateral c : collateralRepo.findByUser_UserId(userId)) {
            if (oidStr.equals(c.getValuationDocument()) || oidStr.equals(c.getNocDocument())) return true;
            if (c.getCollateralType() == CollateralType.property) {
                var p = propertyRepo.findById(c.getCollateralId()).orElse(null);
                if (p != null && oidStr.equals(p.getPropertyDocuments())) return true;
            } else if (c.getCollateralType() == CollateralType.auto) {
                var a = autoRepo.findById(c.getCollateralId()).orElse(null);
                if (a != null && oidStr.equals(a.getOwnershipDocument())) return true;
            } else if (c.getCollateralType() == CollateralType.jewellery) {
                var j = jewelleryRepo.findById(c.getCollateralId()).orElse(null);
                if (j != null && oidStr.equals(j.getDocuments())) return true;
            } else if (c.getCollateralType() == CollateralType.securities) {
                var s = securitiesRepo.findById(c.getCollateralId()).orElse(null);
                if (s != null && oidStr.equals(s.getOwnershipDocuments())) return true;
            }
        }
        return false;
    }

    public InputStream getFileByOid(long oid) throws IOException {
        return largeObjectService.openForRead(oid);
    }
}
