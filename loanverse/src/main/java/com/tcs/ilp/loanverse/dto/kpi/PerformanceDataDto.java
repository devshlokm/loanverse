package com.tcs.ilp.loanverse.dto.kpi;

import java.util.List;
import java.util.Map;

public record PerformanceDataDto(
        Map<String, Number> totals,                 // for cards
        List<Map<String, Object>> timeSeries,       // [{date:..., metric1:..., metric2:...}]
        List<Map<String, Object>> byBranch,         // [{branchId:..., value:...}]
        List<Map<String, Object>> byOfficer,        // [{userId:..., value:...}]
        List<Map<String, Object>> byProduct         // [{productCode:..., value:...}]
) {}
