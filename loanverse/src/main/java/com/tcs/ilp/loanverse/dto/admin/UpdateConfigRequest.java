
package com.tcs.ilp.loanverse.dto.admin;


import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

@Data
public class UpdateConfigRequest {
    @NotNull
    private Map<String, Object> config;
    private String ifMatch; // optional; alternative to If-Match header
}

