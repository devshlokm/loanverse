
// dto/loan/MarkNotificationReadRequest.java
package com.tcs.ilp.loanverse.dto.loan;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class MarkNotificationReadRequest {
    @NotNull private Long notificationId;
}
