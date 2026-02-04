package com.tcs.ilp.loanverse.dto.bank;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PerformanceSeriesPoint {
    private String bucket; // ISO timestamp bucket start
    private Long applications;
    private Long loans;
}
