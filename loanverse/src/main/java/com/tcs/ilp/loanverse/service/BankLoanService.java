
// src/main/java/com/tcs/ilp/loanverse/service/BankLoanService.java
package com.tcs.ilp.loanverse.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tcs.ilp.loanverse.dto.bank.*;
import com.tcs.ilp.loanverse.entity.*;
import com.tcs.ilp.loanverse.entity.enums.*;
import com.tcs.ilp.loanverse.exception.*;
import com.tcs.ilp.loanverse.repo.*;
import com.tcs.ilp.loanverse.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class BankLoanService {

    private final TaskRepository taskRepo;
    private final LoanApplicationDetailRepository ladRepo;
    private final LoanApplicationRepository laRepo;
    private final FieldTaskRepository fieldTaskRepo;
    private final BankEmployeeRepository bankEmpRepo;
    private final UserRepository userRepo;
    private final CustomerProfileRepository custRepo;
    private final ConfigService configService;
    private final KfsRepository kfsRepo;
    private final IncomeDetailsRepository incomeRepo;
    private final com.tcs.ilp.loanverse.repo.CollateralRepository collateralRepo;
    private final com.tcs.ilp.loanverse.repo.AuctionApplicationRepository auctionAppRepo;

    private final ObjectMapper mapper = new ObjectMapper();

    // get tasks for a bank user
    @Transactional(readOnly = true)
    public Page<Task> getTasks(Long userId, Pageable pageable) {
        return taskRepo.findByUser_UserId(userId, pageable);
    }

    @Transactional(readOnly = true)
    public Task getTask(Long taskId) {
        Long uid = SecurityUtils.currentUserIdOrThrow();
        var task = taskRepo.findById(taskId).orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Task not found"));
        if (!Objects.equals(task.getUser().getUserId(), uid)) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "Forbidden");
        }
        return task;
    }

    /** Check if current bank user can access a file (OID) via their assigned tasks (loan/field). */
    @Transactional(readOnly = true)
    public boolean canAccessFileOid(long oid) {
        Long uid = SecurityUtils.currentUserIdOrThrow();
        String oidStr = String.valueOf(oid);
        Set<Long> allowedLadIds = new HashSet<>();
        Page<Task> tasks = taskRepo.findByUser_UserId(uid, Pageable.unpaged());
        for (Task t : tasks) {
            if (t.getType() == TaskType.loan_application) {
                ladRepo.findByTask_TaskId(t.getTaskId()).map(LoanApplicationDetail::getLoanApplicationId).ifPresent(allowedLadIds::add);
            } else if (t.getType() == TaskType.field_task) {
                fieldTaskRepo.findByTask_TaskId(t.getTaskId())
                        .map(ft -> ft.getLoanApplication().getLoanApplicationId())
                        .ifPresent(allowedLadIds::add);
            }
        }
        if (allowedLadIds.isEmpty()) return false;
        for (LoanApplicationDetail lad : ladRepo.findByAddressProofOrIdProof(oidStr, oidStr)) {
            if (allowedLadIds.contains(lad.getLoanApplicationId())) return true;
        }
        for (IncomeDetails inc : incomeRepo.findByItrProofOrPaySlipOrBankStatement(oidStr, oidStr, oidStr)) {
            if (allowedLadIds.contains(inc.getLoanApplicationId())) return true;
        }
        for (Collateral col : collateralRepo.findByValuationDocumentOrNocDocument(oidStr, oidStr)) {
            for (LoanApplicationDetail lad : ladRepo.findByCollateral_CollateralId(col.getCollateralId())) {
                if (allowedLadIds.contains(lad.getLoanApplicationId())) return true;
            }
        }
        for (var aa : auctionAppRepo.findByNetWorthCertificateDocumentOrIdentityProofDocument(oidStr, oidStr)) {
            if (aa.getTask() != null && Objects.equals(aa.getTask().getUser().getUserId(), uid)) return true;
        }
        return false;
    }

    // assign field task to least-loaded FO in branch
    @Transactional
    public void assignFieldTask(AssignFieldTaskRequest req) {
        Long uid = SecurityUtils.currentUserIdOrThrow();
        Task task = taskRepo.findByTaskIdAndType(req.getTaskId(), TaskType.loan_application)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Task not found"));
        if (!Objects.equals(task.getUser().getUserId(), uid)) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "Forbidden");
        }
        var lad = ladRepo.findByTask_TaskId(task.getTaskId()).orElseThrow(() ->
                new ApiException(ErrorCode.NOT_FOUND, "Loan application detail not found"));
        var branch = lad.getBranch();
        if (branch == null) throw new ApiException(ErrorCode.VALIDATION_ERROR, "No branch on application");

        Long foUserId = bankEmpRepo.findLeastLoadedFieldOfficer(branch.getBranchId())
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "No field officer"));
        var foUser = userRepo.findById(foUserId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "User not found"));

        // create a new task for field officer
        var fieldTask = Task.builder()
                .type(TaskType.field_task)
                .dueDate(OffsetDateTime.now().plusDays(2))
                .user(foUser)
                .logs("{\"created_from_task\":"+task.getTaskId()+"}")
                .status("open")
                .build();
        taskRepo.save(fieldTask);

        // link field_task entity
        var ft = FieldTask.builder()
                .task(fieldTask)
                .user(foUser)
                .loanApplication(lad.getLoanApplication())
                .visitDate(OffsetDateTime.now().toLocalDate().plusDays(1))
                .documentPath("")
                .build();
        fieldTaskRepo.save(ft);
    }

    // get loan task detail (fat payload)
    @Transactional(readOnly = true)
    public Map<String, Object> getLoanTask(Long taskId) {
        Long uid = SecurityUtils.currentUserIdOrThrow();
        var task = taskRepo.findById(taskId).orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Task not found"));
        if (!Objects.equals(task.getUser().getUserId(), uid)) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "Forbidden");
        }
        var lad = ladRepo.findByTask_TaskId(task.getTaskId()).orElse(null);
        var la = lad != null ? lad.getLoanApplication() :
                laRepo.findById(task.getTaskId()).orElse(null);
        var usr = la.getUser();
        var cp = custRepo.findById(usr.getUserId());

        var out = new java.util.LinkedHashMap<String, Object>();
        out.put("task", task);
        out.put("loan_application", la);
        out.put("detail", lad);
        if (la != null && la.getLoanApplicationId() != null) {
            out.put("income", incomeRepo.findById(la.getLoanApplicationId()).orElse(null));
        }
        out.put("customer_profile", cp);
        if (lad != null && lad.getCollateral() != null) {
            out.put("collateral", lad.getCollateral());
        }
        return out;
    }

    // loan application decision workflow:
    // LO approve -> reassign to Branch Manager; BM approve -> complete and create KFS
    @Transactional
    public void loanApplicationDecision(LoanApplicationDecisionRequest req) {
        Long uid = SecurityUtils.currentUserIdOrThrow();
        var task = taskRepo.findById(req.getTaskId())
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Task not found"));
        if (!Objects.equals(task.getUser().getUserId(), uid)) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "Forbidden");
        }
        if (task.getType() != TaskType.loan_application)
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Not a loan application task");

        var lad = ladRepo.findByTask_TaskId(task.getTaskId()).orElseThrow(() ->
                new ApiException(ErrorCode.NOT_FOUND, "Loan application detail not found"));

        var la = lad.getLoanApplication();

        // Reject
        if (!req.getApprove()) {
            la.setStatus(LoanApplicationStatus.rejected);
            lad.setRejectReason(req.getRejectReason());
            task.setStatus("closed");
            ladRepo.save(lad);
            laRepo.save(la);
            taskRepo.save(task);
            return;
        }

        // Approve:
        var currentAssignee = task.getUser();
        if (currentAssignee == null) throw new ApiException(ErrorCode.VALIDATION_ERROR, "Task has no assignee");

        if (currentAssignee.getRole() == UserRole.loan_officer) {
            // Promote to Branch Manager
            Long bmUserId = findBranchManagerUserId(lad.getBranch().getBranchId());
            var bmUser = userRepo.findById(bmUserId)
                    .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "BM not found"));
            // save current LO id in logs
            task.setLogs("{\"prev_assignee\":"+currentAssignee.getUserId()+"}");
            task.setUser(bmUser);
            taskRepo.save(task);
            la.setStatus(LoanApplicationStatus.under_review_branch_manager);
            lad.setLoanOfficerCheckList(req.getLoanChecklist());
            ladRepo.save(lad);
            laRepo.save(la);

        } else if (currentAssignee.getRole() == UserRole.management) { // treating BM as management
            // Create KFS and close task
            createKfsFor(lad, req.getCibilScore());
            task.setStatus("closed");
            taskRepo.save(task);
            la.setStatus(LoanApplicationStatus.kfs_ready);
            laRepo.save(la);
        } else {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "Unexpected assignee role");
        }
    }

    private Long findBranchManagerUserId(Long branchId) {
        // Simplified: find least-loaded 'management' in branch
        // Reuse LO finder or create an equivalent query; for now, return least-loaded LO as placeholder
        return bankEmpRepo.findLeastLoadedBranchManager(branchId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "No manager"));
    }

//    private void createKfsFor(LoanApplicationDetail lad) {
//        var la = lad.getLoanApplication();
//        var interestRate = ((Number) configService.getConfig().getOrDefault("loan_interest_rate", 12.0)).doubleValue();
//
//        var amount = lad.getLoanAmount();
//        var tenure = lad.getLoanTenure();
//        var monthlyRate = interestRate / 12 / 100.0;
//        var pow = Math.pow(1 + monthlyRate, tenure);
//        var emi = amount.multiply(BigDecimal.valueOf((monthlyRate * pow) / (pow - 1)));
//
//        var scheduleJson = "{\"type\":\"flat\",\"note\":\"sample\"}";
//
//        var kfs = Kfs.builder()
//                .loanApplication(la)
//                .loanAmount(amount)
//                .loanTenure(tenure)
//                .loanInterestRate(interestRate)
//                .repaymentSchedule(scheduleJson)
//                .monthlyEmi(emi)
//                .build();
//        kfsRepo.save(kfs);
//    }

    private void createKfsFor(LoanApplicationDetail lad, Integer creditScore) {
        var la = lad.getLoanApplication();

        // ---------- 1) Amount & Tenure ----------
        BigDecimal amount = lad.getLoanAmount();
        int tenure = lad.getLoanTenure();

        // ---------- 2) Resolve effective interest rate from config ----------
        double annualRatePercent = computeEffectiveRateFromConfig(lad, creditScore);

        // ---------- 3) EMI calculation (standard amortization) ----------
        BigDecimal monthlyRate = BigDecimal.valueOf(annualRatePercent)
                .divide(BigDecimal.valueOf(12 * 100.0), 16, java.math.RoundingMode.HALF_UP);
        BigDecimal emi;
        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            // Edge case: 0% interest (unlikely) -> straight division
            emi = amount.divide(BigDecimal.valueOf(tenure), 2, java.math.RoundingMode.HALF_UP);
        } else {
            // EMI = P * r * (1+r)^n / ((1+r)^n - 1)
            BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate);
            BigDecimal pow = onePlusR.pow(tenure);
            BigDecimal numerator = amount.multiply(monthlyRate).multiply(pow);
            BigDecimal denominator = pow.subtract(BigDecimal.ONE);
            emi = numerator.divide(denominator, 2, java.math.RoundingMode.HALF_UP);
        }

        // ---------- 4) Build flat schedule (same EMI each month) ----------
        // Start from next month, same day as the anchor date (loan application createdAt).
        var anchor = (la.getCreatedAt() != null ? la.getCreatedAt() : OffsetDateTime.now());
        var start = anchor.toLocalDate();
        int dayOfMonth = start.getDayOfMonth();

        var instalments = new java.util.ArrayList<java.util.Map<String, Object>>(tenure);
        java.time.LocalDate due = start.plusMonths(1);
        for (int i = 0; i < tenure; i++) {
            java.time.LocalDate target = due.plusMonths(i);
            int len = target.lengthOfMonth();
            java.time.LocalDate adj = target.withDayOfMonth(Math.min(dayOfMonth, len));
            instalments.add(java.util.Map.of(
                    "due_date", adj.toString(),
                    "emi", emi
            ));
        }

        // Optional context for the schedule JSON
        var scheduleNode = mapper.createObjectNode();
        scheduleNode.put("type", "flat");
        scheduleNode.put("anchor_date", start.toString());
        scheduleNode.put("start_from_next_month", true);
        scheduleNode.put("annual_interest_percent", annualRatePercent);
        scheduleNode.put("emi_type", "equal_installments");
        scheduleNode.set("instalments", mapper.valueToTree(instalments));

        // ---------- 5) Persist KFS ----------
        var kfs = Kfs.builder()
                .loanApplication(la)
                .loanAmount(amount)
                .loanTenure(tenure)
                .loanInterestRate(annualRatePercent)
                .repaymentSchedule(scheduleNode.toString())
                .monthlyEmi(emi)
                .build();

        kfsRepo.save(kfs);
    }

    @SuppressWarnings("unchecked")
    private double computeEffectiveRateFromConfig(LoanApplicationDetail lad, Integer creditScore) {
        Map<String, Object> cfg = configService.getConfig();

        // Benchmarks
        Map<String, Object> benchmarks = (Map<String, Object>) cfg.getOrDefault("benchmarks", Map.of());
        Number repoNum = (Number) benchmarks.get("rbi_repo_rate_percent");
        if (repoNum == null) {
            throw new ApiException(ErrorCode.SERVER_ERROR, "RBI repo rate not configured");
        }
        double rbiRepo = repoNum.doubleValue();

        // Product section
        String loanTypeKey = lad.getLoanType().name(); // enum -> e.g. home_loan
        Map<String, Object> products = (Map<String, Object>) cfg.getOrDefault("loan_products", Map.of());
        Map<String, Object> product = (Map<String, Object>) products.get(loanTypeKey);
        if (product == null) {
            throw new ApiException(ErrorCode.SERVER_ERROR, "Config missing for loan type: " + loanTypeKey);
        }

        // Rates
        Map<String, Object> rates = (Map<String, Object>) product.getOrDefault("rates", Map.of());
        Number spreadBpsNum = (Number) rates.getOrDefault("eblr_spread_bps", 0);
        Number floorRateNum = (Number) rates.getOrDefault("floor_rate", 0.0);
        Number ceilingRateNum = (Number) rates.getOrDefault("ceiling_rate", 100.0);

        double eblr = rbiRepo + spreadBpsNum.doubleValue() / 100.0;

        // Risk adjustments
        Map<String, Object> risk = (Map<String, Object>) product.getOrDefault("risk_adjustments", Map.of());

        // credit_score_bps -> use CIBIL when provided (management approval)
        int creditBps = resolveCreditBps((java.util.List<Map<String, Object>>) risk.get("credit_score_bps"), creditScore);

        // age_bps
        int ageYears = resolveAgeYears(lad.getLoanApplication().getUser().getUserId());
        int ageBps = resolveAgeBps((java.util.List<Map<String, Object>>) risk.get("age_bps"), ageYears);

        // employment_bps
        String empType = resolveEmploymentType(lad.getLoanApplication().getLoanApplicationId()); // "salaried" / "self_employed"
        int empBps = resolveEmploymentBps((Map<String, Object>) risk.get("employment_bps"), empType);

        // ltv_bps
        int ltvBps = 0;
        // Only if collateral exists (for unsecured products collateral is null and this stays 0)
        var col = lad.getCollateral();
        if (col != null && col.getValuation() != null && lad.getLoanAmount() != null && lad.getLoanAmount().signum() > 0) {
            BigDecimal ltv = lad.getLoanAmount()
                    .divide(col.getValuation(), 6, java.math.RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
            ltvBps = resolveLtvBps((java.util.List<Map<String, Object>>) risk.get("ltv_bps"), ltv.doubleValue());
        }

        double floor = floorRateNum.doubleValue();
        double ceiling = ceilingRateNum.doubleValue();

        double finalRate = eblr + (creditBps + ageBps + empBps + ltvBps) / 100.0;
        if (finalRate < floor) finalRate = floor;
        if (finalRate > ceiling) finalRate = ceiling;

        return round2(finalRate);
    }

    // private Integer sanitizeCreditScore(Integer score) {
    //     if (score == null) return null;
    //     if (score < 300) return 300;
    //     if (score > 900) return 900;
    //     return score;
    // }
    private int resolveCreditBps(java.util.List<Map<String, Object>> bands, Integer cibilScore) {
        if (bands == null || bands.isEmpty()) return 0;
        if (cibilScore == null) {
            // Neutral if unknown: try to find a band with bps == 0; else 0.
            return bands.stream()
                    .filter(m -> ((Number) m.getOrDefault("bps", 0)).intValue() == 0)
                    .findFirst()
                    .map(m -> ((Number) m.get("bps")).intValue())
                    .orElse(0);
        }
        for (Map<String, Object> m : bands) {
            int min = ((Number) m.getOrDefault("min", 300)).intValue();
            int max = ((Number) m.getOrDefault("max", 900)).intValue();
            if (cibilScore >= min && cibilScore <= max) {
                return ((Number) m.getOrDefault("bps", 0)).intValue();
            }
        }
        return 0;
    }

    private int resolveAgeYears(Long userId) {
        var cp = custRepo.findById(userId)
                .orElseThrow(() -> new ApiException(ErrorCode.NOT_FOUND, "Profile not found"));
        var dob = cp.getDateOfBirth();
        if (dob == null) return 0;
        return java.time.Period.between(dob, java.time.LocalDate.now()).getYears();
    }

    private int resolveAgeBps(java.util.List<Map<String, Object>> bands, int ageYears) {
        if (bands == null) return 0;
        for (Map<String, Object> m : bands) {
            int min = ((Number) m.getOrDefault("min", 0)).intValue();
            int max = ((Number) m.getOrDefault("max", 200)).intValue();
            if (ageYears >= min && ageYears <= max) {
                return ((Number) m.getOrDefault("bps", 0)).intValue();
            }
        }
        return 0;
    }

    private String resolveEmploymentType(Long loanApplicationId) {
        return incomeRepo.findById(loanApplicationId)
                .map(inc -> inc.getSalariedOrSelfEmployed() == com.tcs.ilp.loanverse.entity.enums.EmploymentType.salaried
                        ? "salaried" : "self_employed")
                .orElse("salaried"); // default neutral
    }

    private int resolveEmploymentBps(Map<String, Object> map, String key) {
        if (map == null || key == null) return 0;
        Object v = map.get(key);
        return (v instanceof Number) ? ((Number) v).intValue() : 0;
    }

    private int resolveLtvBps(java.util.List<Map<String, Object>> bands, double ltv) {
        if (bands == null || bands.isEmpty()) return 0;
        // Choose the first band whose max_ltv >= actual LTV (bands usually sorted ascending)
        return bands.stream()
                .sorted(java.util.Comparator.comparingDouble(m -> ((Number) m.getOrDefault("max_ltv", 100)).doubleValue()))
                .filter(m -> ltv <= ((Number) m.getOrDefault("max_ltv", 100)).doubleValue())
                .findFirst()
                .map(m -> ((Number) m.getOrDefault("bps", 0)).intValue())
                .orElse(0);
    }

    private double round2(double v) {
        return new java.math.BigDecimal(v).setScale(2, java.math.RoundingMode.HALF_UP).doubleValue();
    }
}
