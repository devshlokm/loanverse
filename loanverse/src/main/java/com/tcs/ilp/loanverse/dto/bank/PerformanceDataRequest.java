
// src/main/java/com/tcs/ilp/loanverse/dto/bank/PerformanceDataRequest.java
package com.tcs.ilp.loanverse.dto.bank;
import lombok.Data;
import java.time.OffsetDateTime;

@Data
public class PerformanceDataRequest {
    // bucket = day | week | month
    private String bucket = "day";
    private OffsetDateTime from;
    private OffsetDateTime to;
}
