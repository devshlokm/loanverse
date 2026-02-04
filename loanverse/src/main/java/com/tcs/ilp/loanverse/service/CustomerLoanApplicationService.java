
// service/CustomerLoanApplicationService.java
package com.tcs.ilp.loanverse.service;

import com.tcs.ilp.loanverse.dto.loan.*;
import com.tcs.ilp.loanverse.entity.*;
import com.tcs.ilp.loanverse.entity.enums.*;
import com.tcs.ilp.loanverse.exception.ApiException;
import com.tcs.ilp.loanverse.exception.ErrorCode;
import com.tcs.ilp.loanverse.repo.*;
import com.tcs.ilp.loanverse.util.Dates;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerLoanApplicationService {

    private final UserRepository userRepo;
    private final CustomerProfileRepository profileRepo;
    
    private final LoanApplicationRepository loanAppRepo;
    private final LoanApplicationDetailRepository loanAppDetailRepo;
    
    private final TaskRepository taskRepo;
    private final BranchRepository branchRepo;
    private final BankEmployeeRepository bankEmpRepo;
    private final LoanRepository loanRepo;
    private final TransactionEntryRepository txnRepo;
    private final NotificationRepository notifRepo;
    private final com.tcs.ilp.loanverse.repo.KfsRepository kfsRepo; // add this repo (simple JpaRepository<Kfs, Long>)
    private final LogService logService;

    // === /cust/get-user
    @Transactional(readOnly = true, transactionManager = "postgresTransactionManager")
    public UserDetailResponse getUser(Long userId) {
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found"));

        CustomerProfile profile = profileRepo.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Profile not found"));

        Address addr = profile.getAddress();

        var userDto = UserDetailResponse.UserDto.builder()
                .userId(user.getUserId())
                .firstName(user.getFirstName()).middleName(user.getMiddleName()).lastName(user.getLastName())
                .email(user.getEmail()).phone(user.getPhone())
                .role(user.getRole().name()).status(user.getStatus())
                .build();

        var profDto = UserDetailResponse.ProfileDto.builder()
                .dateOfBirth(profile.getDateOfBirth())
                .pan(mask(profile.getPan()))
                .aadhar(maskA(profile.getAadhar()))
                .addressLine1(addr != null ? addr.getAddressLine1() : null)
                .addressLine2(addr != null ? addr.getAddressLine2() : null)
                .pincode(addr != null ? addr.getPincode() : null)
                .city(addr != null ? addr.getCity() : null)
                .state(addr != null ? addr.getState() : null)
                .build();

        return UserDetailResponse.builder().user(userDto).customerProfile(profDto).build();
    }

    // === /cust/save-loan-application-state
    @Transactional("postgresTransactionManager")
    public SaveLoanStateResponse saveLoanState(long userId, SaveLoanStateRequest req) {
        LoanApplication app;

        if (req.getLoanApplicationId() != null) {
            app = loanAppRepo.findByLoanApplicationIdAndUser_UserId(req.getLoanApplicationId(), userId)
                    .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Loan application not found"));
            app.setState(toJson(req.getState()));
            app.setUpdatedAt(OffsetDateTime.now());
            loanAppRepo.save(app);
        } else {
            app = LoanApplication.builder()
                    .user(userRepo.getReferenceById(userId))
                    .createdAt(OffsetDateTime.now())
                    .status(LoanApplicationStatus.incomplete)
                    .state(toJson(req.getState()))
                    .build();
            app = loanAppRepo.save(app);

            // Ensure detail row exists minimally
            LoanApplicationDetail det = LoanApplicationDetail.builder()
                    .loanApplication(app)
                    .loanType(req.getLoanType())
                    .termsAndCondition(Boolean.FALSE) // default until apply
                    .loanAmount(BigDecimal.ZERO) // updated later
                    .loanTenure(0)
                    .build();
            loanAppDetailRepo.save(det);
        }
        logService.log(userRepo.getReferenceById(userId), "CUST_SAVE_LOAN_STATE");
        return SaveLoanStateResponse.builder().loanApplicationId(app.getLoanApplicationId()).build();
    }

    // === /cust/apply-loan
    @Transactional("postgresTransactionManager")
    public Long applyLoan(Long userId, ApplyLoanRequest req) {
        if (!Boolean.TRUE.equals(req.getConfirm())) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Confirm must be true");
        }

        // Load app + detail
        LoanApplication app = loanAppRepo.findByLoanApplicationIdAndUser_UserId(req.getLoanApplicationId(), userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Loan application not found"));

        LoanApplicationDetail det = loanAppDetailRepo.findById(app.getLoanApplicationId())
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Loan application detail missing"));

        // Basic validation from state (MVP)
        Map<String,Object> state = fromJson(app.getState());
        validateStateForApply(det.getLoanType(), state);

        // Persist main fields from state into detail
        // expected keys: loan_amount, loan_tenure, terms_and_condition, address_proof, id_proof, moratorium_months
        BigDecimal amount = new BigDecimal(String.valueOf(state.getOrDefault("loan_amount","0")));
        int tenure = Integer.parseInt(String.valueOf(state.getOrDefault("loan_tenure","0")));
        boolean tac = Boolean.parseBoolean(String.valueOf(state.getOrDefault("terms_and_condition","false")));

        det.setLoanAmount(amount);
        det.setLoanTenure(tenure);
        det.setTermsAndCondition(tac);
        det.setAddressProof((String) state.getOrDefault("address_proof", null));
        det.setIdProof((String) state.getOrDefault("id_proof", null));
        if (state.containsKey("moratorium_months")) {
            det.setMoratoriumMonths(Integer.parseInt(String.valueOf(state.get("moratorium_months"))));
        }
        loanAppDetailRepo.save(det);

        // Select branch by pincode from customer's address
        CustomerProfile profile = profileRepo.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Profile not found"));
        Address addr = profile.getAddress();
        if (addr == null || addr.getPincode() == null) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Pincode not available");
        }
        Branch branch =
                branchRepo.findByServiceablePincode(addr.getPincode())
                        .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "No branch serves this pincode"));


        det.setBranch(branch);
        loanAppDetailRepo.save(det);

        // Assign task to least-loaded loan officer in that branch
        Long assigneeUserId = pickLeastLoadedLoanOfficer(branch.getBranchId());
        if (assigneeUserId == null) {
            throw new ApiException(ErrorCode.NOT_FOUND, "No loan officer available in branch");
        }

        Task task = Task.builder()
                .type(TaskType.loan_application)
                .dueDate(OffsetDateTime.now().plusDays(3))
                .user(userRepo.getReferenceById(assigneeUserId))
                .status("open")
                .build();
        task = taskRepo.save(task);

        det.setTask(task);
        loanAppDetailRepo.save(det);

        app.setStatus(LoanApplicationStatus.under_review_loan_officer);
        app.setUpdatedAt(OffsetDateTime.now());
        loanAppRepo.save(app);

        logService.log(userRepo.getReferenceById(userId), "CUST_APPLY_LOAN");
        return app.getLoanApplicationId();
    }

    // === /cust/get-kfs-id (loan_application/:id)
    @Transactional(readOnly = true, transactionManager = "postgresTransactionManager")
    public KfsResponseDto getKfs(Long userId, Long loanApplicationId) {
        loanAppRepo.findByLoanApplicationIdAndUser_UserId(loanApplicationId, userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Loan application not found"));
        Kfs kfs = kfsRepo.findById(loanApplicationId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "KFS not ready"));
        return KfsResponseDto.builder()
                .loanApplicationId(loanApplicationId)
                .loanAmount(kfs.getLoanAmount())
                .loanTenure(kfs.getLoanTenure())
                .loanInterestRate(kfs.getLoanInterestRate())
                .monthlyEmi(kfs.getMonthlyEmi())
                .repaymentSchedule(fromJsonMap(kfs.getRepaymentSchedule()))
                .build();
    }

    // === /cust/get-loan-application-id (loan_application/:id)
    @Transactional(readOnly = true, transactionManager = "postgresTransactionManager")
    public LoanApplicationDetailResponse getLoanApplication(Long userId, Long loanApplicationId) {
        LoanApplication app = loanAppRepo.findByLoanApplicationIdAndUser_UserId(loanApplicationId, userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Loan application not found"));

        LoanApplicationDetail det = loanAppDetailRepo.findById(loanApplicationId)
                .orElse(null);

        return LoanApplicationDetailResponse.builder()
                .loanApplicationId(app.getLoanApplicationId())
                .status(app.getStatus().name())
                .createdAt(app.getCreatedAt())
                .updatedAt(app.getUpdatedAt())
                .loanType(det != null ? det.getLoanType().name() : null)
                .loanAmount(det != null ? det.getLoanAmount() : null)
                .loanTenure(det != null ? det.getLoanTenure() : null)
                .termsAndCondition(det != null ? det.getTermsAndCondition() : null)
                .moratoriumMonths(det != null ? det.getMoratoriumMonths() : null)
                .taskId(det != null && det.getTask() != null ? det.getTask().getTaskId() : null)
                .loanId(det != null && det.getLoan() != null ? det.getLoan().getLoanId() : null)
                .rejectReason(det != null ? det.getRejectReason() : null)
                .state(fromJson(app.getState()))
                .fieldCheckList(det != null ? fromJson(det.getFieldCheckList()) : null)
                .loanOfficerCheckList(det != null ? fromJson(det.getLoanOfficerCheckList()) : null)
                .build();
    }

    // === /cust/send-kfs-response-id (loan_application/:id)
    @Transactional("postgresTransactionManager")
    public void handleKfsResponse(Long userId, Long loanApplicationId, String response) {
        LoanApplication app = loanAppRepo.findByLoanApplicationIdAndUser_UserId(loanApplicationId, userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Loan application not found"));

        LoanApplicationDetail det = loanAppDetailRepo.findById(loanApplicationId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Loan application detail not found"));

        if (!"accept".equalsIgnoreCase(response) && !"decline".equalsIgnoreCase(response)) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Invalid response");
        }

        if ("decline".equalsIgnoreCase(response)) {
            app.setStatus(LoanApplicationStatus.rejected);
            app.setUpdatedAt(OffsetDateTime.now());
            det.setRejectReason("KFS declined by user");
            loanAppDetailRepo.save(det);
            loanAppRepo.save(app);
            return;
        }

        // accept -> create loan account from KFS
        Kfs kfs = kfsRepo.findById(loanApplicationId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "KFS not found"));

        Loan loan = Loan.builder()
                .user(userRepo.getReferenceById(userId))
                .currentInterestRate(kfs.getLoanInterestRate())
                .totalOutstanding(kfs.getLoanAmount())   // initial outstanding = sanctioned (MVP)
                .totalLimit(kfs.getLoanAmount())
                .status(LoanStatusType.normal)
                .branch(det.getBranch())
                .createdAt(OffsetDateTime.now())
                .ltvRatio(null)
                .build();
        loan = loanRepo.save(loan);

        det.setLoan(loan);
        loanAppDetailRepo.save(det);

        app.setStatus(LoanApplicationStatus.disbursed);
        app.setUpdatedAt(OffsetDateTime.now());
        loanAppRepo.save(app);
    }

    // === /cust/get-account-statement-id (loan/:id)
    @Transactional(readOnly = true, transactionManager = "postgresTransactionManager")
    public PageResponse<AccountStatementDto> getAccountStatement(Long userId, Long loanId, AccountStatementRequest req) {
        Loan loan = loanRepo.findById(loanId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Loan not found"));
        if (!loan.getUser().getUserId().equals(userId)) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "Unauthorized");
        }

        int page = Math.max(0, req.getPage() - 1);
        Pageable pageable = PageRequest.of(page, req.getSize(), Sort.by(Sort.Direction.DESC, "timeStamp"));

        OffsetDateTime from = Dates.parseOrNull(req.getFrom());
        OffsetDateTime to = Dates.parseOrNull(req.getTo());

        Page<TransactionEntry> pg = (from != null && to != null)
                ? txnRepo.findByLoan_LoanIdAndTimeStampBetween(loanId, from, to, pageable)
                : txnRepo.findByLoan_LoanId(loanId, pageable);

        List<AccountStatementDto> items = pg.getContent().stream().map(t ->
                AccountStatementDto.builder()
                        .transactionId(t.getTransactionId())
                        .type(t.getType().name())
                        .amount(t.getAmount())
                        .description(t.getDescription())
                        .timeStamp(t.getTimeStamp())
                        .build()
        ).toList();

        return PageResponse.<AccountStatementDto>builder()
                .items(items)
                .page(req.getPage())
                .size(req.getSize())
                .total(pg.getTotalElements())
                .build();
    }

    // === /cust/get-loan-id (loan/:id)
    @Transactional(readOnly = true, transactionManager = "postgresTransactionManager")
    public LoanResponse getLoan(Long userId, Long loanId) {
        Loan loan = loanRepo.findById(loanId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Loan not found"));
        if (!loan.getUser().getUserId().equals(userId)) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "Unauthorized");
        }

        // Totals
        Pageable pageable = PageRequest.of(0, 100, Sort.by(Sort.Direction.DESC, "timeStamp"));
        Page<TransactionEntry> txns = txnRepo.findByLoan_LoanId(loanId, pageable);
        BigDecimal credits = txns.getContent().stream()
                .filter(t -> t.getType() == TransactionType.credit)
                .map(TransactionEntry::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal debits = txns.getContent().stream()
                .filter(t -> t.getType() == TransactionType.debit)
                .map(TransactionEntry::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        // Try to fetch EMI from KFS if linked
        LoanApplicationDetail det = loanAppDetailRepo.findAll().stream()
                .filter(d -> d.getLoan() != null && d.getLoan().getLoanId().equals(loanId))
                .findFirst().orElse(null);

        BigDecimal monthlyEmi = null;
        if (det != null) {
            var kfs = kfsRepo.findById(det.getLoanApplication().getLoanApplicationId()).orElse(null);
            if (kfs != null) monthlyEmi = kfs.getMonthlyEmi();
        }

        return LoanResponse.builder()
                .loanId(loan.getLoanId())
                .currentInterestRate(loan.getCurrentInterestRate())
                .totalOutstanding(loan.getTotalOutstanding())
                .totalLimit(loan.getTotalLimit())
                .status(loan.getStatus().getDbValue()) // if you added getDbValue; else loan.getStatus().name()
                .branchId(loan.getBranch() != null ? loan.getBranch().getBranchId() : null)
                .createdAt(loan.getCreatedAt())
                .ltvRatio(loan.getLtvRatio())
                .totalCredits(credits)
                .totalDebits(debits)
                .monthlyEmi(monthlyEmi)
                .statements(txns.getContent().stream().map(t -> LoanResponse.Txn.builder()
                        .transactionId(t.getTransactionId())
                        .type(t.getType().name())
                        .amount(t.getAmount())
                        .description(t.getDescription())
                        .timeStamp(t.getTimeStamp()).build()).toList())
                .build();
    }

    // === /notifications/get-notifications
    @Transactional(readOnly = true, transactionManager = "postgresTransactionManager")
    public PageResponse<Notification> getNotifications(Long userId, NotificationsGetRequest req) {
        int page = Math.max(0, req.getPage() - 1);
        Pageable pageable = PageRequest.of(page, req.getSize());
        Page<Notification> pg = notifRepo.findByUser_UserIdOrderByTimeStampDesc(userId, pageable);
        return PageResponse.<Notification>builder()
                .items(pg.getContent()).page(req.getPage()).size(req.getSize()).total(pg.getTotalElements())
                .build();
    }

    // === /notifications/mark-notification-read
    @Transactional("postgresTransactionManager")
    public void markNotificationRead(Long userId, Long notificationId) {
        Notification n = notifRepo.findById(notificationId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Notification not found"));
        if (!n.getUser().getUserId().equals(userId)) throw new ApiException(ErrorCode.UNAUTHORIZED, "Unauthorized");
        n.setIsRead(true);
        notifRepo.save(n);
    }

    // === /bank/get-repayment-health-data (simple pageable loans by filters)
    @Transactional(readOnly = true, transactionManager = "postgresTransactionManager")
    public PageResponse<LoanResponse> getRepaymentHealthData(RepaymentHealthDataRequest req) {
        int page = Math.max(0, req.getPage() - 1);
        Pageable pageable = PageRequest.of(page, req.getSize(), Sort.by(Sort.Direction.DESC, "createdAt"));

        Long branchId = req.getFilters().getBranchId();
        String statusStr = req.getFilters().getStatus();
        Page<Loan> pg;

        if (branchId != null && statusStr != null) {
            LoanStatusType status = LoanStatusType.fromDb(statusStr); // if you added converter; else map manually
            pg = loanRepo.findByBranch_BranchIdAndStatus(branchId, status, pageable);
        } else if (branchId != null) {
            pg = loanRepo.findByBranch_BranchId(branchId, pageable);
        } else if (statusStr != null) {
            LoanStatusType status = LoanStatusType.fromDb(statusStr);
            pg = loanRepo.findByStatus(status, pageable);
        } else {
            pg = loanRepo.findAll(pageable);
        }

        List<LoanResponse> items = pg.getContent().stream().map(l ->
                LoanResponse.builder()
                        .loanId(l.getLoanId())
                        .currentInterestRate(l.getCurrentInterestRate())
                        .totalOutstanding(l.getTotalOutstanding())
                        .totalLimit(l.getTotalLimit())
                        .status(l.getStatus().getDbValue()) // adjust if no getDbValue
                        .branchId(l.getBranch() != null ? l.getBranch().getBranchId() : null)
                        .createdAt(l.getCreatedAt())
                        .ltvRatio(l.getLtvRatio())
                        .build()
        ).toList();

        return PageResponse.<LoanResponse>builder()
                .items(items).page(req.getPage()).size(req.getSize()).total(pg.getTotalElements())
                .build();
    }

    // ---------- helpers ----------
    private Long pickLeastLoadedLoanOfficer(Long branchId) {
        List<BankEmployee> officers = bankEmpRepo.findActiveLoanOfficersByBranch(branchId);
        if (officers.isEmpty()) return null;
        return officers.stream()
                .collect(Collectors.toMap(
                        be -> be.getUser().getUserId(),
                        be -> taskRepo.countByUser_UserIdAndTypeAndStatus(be.getUser().getUserId(), TaskType.loan_application, "open")
                ))
                .entrySet().stream()
                .min(Comparator.comparingLong(Map.Entry::getValue))
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    @SuppressWarnings("unchecked")
    private Map<String,Object> fromJson(String json) {
        if (json == null) return null;
        try { return new com.fasterxml.jackson.databind.ObjectMapper().readValue(json, Map.class); }
        catch (Exception e) { return null; }
    }
    
    private Map<String,Object> fromJsonMap(String json) {
        return fromJson(json);
    }
    private String toJson(Object obj) {
        try { return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(obj); }
        catch (Exception e) { return null; }
    }

    private void validateStateForApply(LoanType loanType, Map<String,Object> state) {
        if (state == null) throw new ApiException(ErrorCode.VALIDATION_ERROR, "State missing");
        List<String> required = List.of("loan_amount","loan_tenure","terms_and_condition");
        for (String k : required) {
            if (!state.containsKey(k)) throw new ApiException(ErrorCode.VALIDATION_ERROR, "Missing: " + k);
        }
        if (!Boolean.parseBoolean(String.valueOf(state.get("terms_and_condition")))) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Terms must be accepted");
        }
        // Add more rules per loanType later via config (US-29)
    }

    private static String mask(String pan) {
        if (pan == null || pan.length() < 10) return "**********";
        return pan.substring(0,2) + "******" + pan.substring(8);
    }
    private static String maskA(String a) {
        if (a == null || a.length() < 12) return "************";
        return "********" + a.substring(8);
    }
}