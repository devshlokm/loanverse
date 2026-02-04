
package com.tcs.ilp.loanverse.dto.admin;

import lombok.*;
import java.time.OffsetDateTime;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class LogItem {
    private Long logId;
    private Long userId;
    private String action;
    private OffsetDateTime timeStamp;
}
