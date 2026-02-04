
// src/main/java/com/tcs/ilp/loanverse/service/BankAnalyticsService.java
package com.tcs.ilp.loanverse.service;

import com.tcs.ilp.loanverse.dto.bank.*;
import com.tcs.ilp.loanverse.repo.AnalyticsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import java.util.*;

@Service
@RequiredArgsConstructor
public class BankAnalyticsService {

    private final AnalyticsRepository analyticsRepo;

    @Transactional(readOnly = true)
    public LoanKpiResponse getLoanKpis(LoanKpiRequest req) {
        var counts = new LinkedHashMap<String, Long>();
        for (Object[] row : analyticsRepo.loanCountsByStatus(req.getBranchId(), req.getFrom(), req.getTo())) {
            counts.put(String.valueOf(row[0]), ((Number)row[1]).longValue());
        }
        var sums = analyticsRepo.loanSums(req.getBranchId(), req.getFrom(), req.getTo());
        BigDecimal totalOutstanding = sums[0] != null ? new BigDecimal(sums[0].toString()) : BigDecimal.ZERO;
        BigDecimal totalLimit = sums[1] != null ? new BigDecimal(sums[1].toString()) : BigDecimal.ZERO;
        return LoanKpiResponse.builder()
                .countsByStatus(counts)
                .totalOutstanding(totalOutstanding)
                .totalLimit(totalLimit)
                .build();
    }

    @Transactional(readOnly = true)
    public ManagementKpiResponse getManagementKpis() {
        var appCounts = new LinkedHashMap<String, Long>();
        for (Object[] row : analyticsRepo.loanAppCountsByStatus(null, null)) {
            appCounts.put(String.valueOf(row[0]), ((Number)row[1]).longValue());
        }
        var loanCounts = new LinkedHashMap<String, Long>();
        for (Object[] row : analyticsRepo.loanCountsByStatus(null, null, null)) {
            loanCounts.put(String.valueOf(row[0]), ((Number)row[1]).longValue());
        }
        var sums = analyticsRepo.loanSums(null, null, null);
        BigDecimal totalOutstanding = sums[0] != null ? new BigDecimal(sums[0].toString()) : BigDecimal.ZERO;
        BigDecimal totalLimit = sums[1] != null ? new BigDecimal(sums[1].toString()) : BigDecimal.ZERO;

        return ManagementKpiResponse.builder()
                .applicationCountsByStatus(appCounts)
                .loanCountsByStatus(loanCounts)
                .totalOutstanding(totalOutstanding)
                .totalLimit(totalLimit)
                .build();
    }

    @Transactional(readOnly = true)
    public List<PerformanceSeriesPoint> getPerformanceData(PerformanceDataRequest req) {
        String bucket = switch (req.getBucket().toLowerCase()) {
            case "week" -> "week";
            case "month" -> "month";
            default -> "day";
        };
        var apps = analyticsRepo.applicationsTimeSeries(bucket, req.getFrom(), req.getTo());
        var loans = analyticsRepo.loansTimeSeries(bucket, req.getFrom(), req.getTo());

        Map<String, Long> appMap = new LinkedHashMap<>();
        for (Object[] r : apps) appMap.put(r[0].toString(), ((Number)r[1]).longValue());
        Map<String, Long> loanMap = new LinkedHashMap<>();
        for (Object[] r : loans) loanMap.put(r[0].toString(), ((Number)r[1]).longValue());

        // Merge keys
        var keys = new TreeSet<String>();
        keys.addAll(appMap.keySet());
        keys.addAll(loanMap.keySet());

        List<PerformanceSeriesPoint> out = new ArrayList<>();
        for (var k : keys) {
            out.add(PerformanceSeriesPoint.builder()
                    .bucket(k)
                    .applications(appMap.getOrDefault(k, 0L))
                    .loans(loanMap.getOrDefault(k, 0L))
                    .build());
        }
        return out;
    }

    @Transactional(readOnly = true)
    public CollateralKpiResponse getCollateralKpis() {
        var typeMap = new LinkedHashMap<String, Long>();
        for (Object[] r : analyticsRepo.collateralCountsByType()) {
            typeMap.put(String.valueOf(r[0]), ((Number)r[1]).longValue());
        }
        var statusMap = new LinkedHashMap<String, Long>();
        for (Object[] r : analyticsRepo.collateralCountsByStatus()) {
            statusMap.put(String.valueOf(r[0]), ((Number)r[1]).longValue());
        }
        var totalVal = analyticsRepo.totalCollateralValuation();
        return CollateralKpiResponse.builder()
                .countsByType(typeMap)
                .countsByStatus(statusMap)
                .totalValuation(totalVal)
                .build();
    }
}
