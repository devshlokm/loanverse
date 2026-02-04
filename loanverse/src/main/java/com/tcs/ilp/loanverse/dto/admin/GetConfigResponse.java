
package com.tcs.ilp.loanverse.dto.admin;


import lombok.Data;

import java.util.Map;

@Data
public class GetConfigResponse {
    private Map<String, Object> config;
    private String etag;
}
