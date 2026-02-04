
// dto/loan/NotificationsGetRequest.java
package com.tcs.ilp.loanverse.dto.loan;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class NotificationsGetRequest {
    @NotNull private Integer page;
    @NotNull private Integer size;
}
