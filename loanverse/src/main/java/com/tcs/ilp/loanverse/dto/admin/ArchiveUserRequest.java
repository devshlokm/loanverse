
package com.tcs.ilp.loanverse.dto.admin;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
public class ArchiveUserRequest {

    @NotNull  private Long userId;
}
