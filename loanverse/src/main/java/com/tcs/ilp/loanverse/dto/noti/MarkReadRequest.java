
// src/main/java/com/tcs/ilp/loanverse/dto/noti/MarkReadRequest.java
package com.tcs.ilp.loanverse.dto.noti;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MarkReadRequest {
    @NotNull
    private Long notificationId;
}
