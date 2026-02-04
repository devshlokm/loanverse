// src/main/java/com/tcs/ilp/loanverse/service/ConfigQueryService.java
package com.tcs.ilp.loanverse.service;

import com.tcs.ilp.loanverse.dto.cust.LoanValidationsDto;
import com.tcs.ilp.loanverse.exception.ApiException;
import com.tcs.ilp.loanverse.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class ConfigQueryService {

    private final ConfigService configService;
    // You can inject a shared ObjectMapper bean if you have one; this keeps it self-contained.
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Returns the 'validations' block from config for the given loanType.
     * Expects config shape:
     * {
     *   "loan_products": {
     *     "<loanType>": { "validations": { ... } }
     *   }
     * }
     */
    public LoanValidationsDto getValidations(String loanType) {
        if (loanType == null || loanType.isBlank()) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "loan_type is required");
        }

        Map<String, Object> cfg = configService.getConfig();
        Object loanProductsObj = cfg.get("loan_products");
        if (!(loanProductsObj instanceof Map<?, ?> loanProducts)) {
            throw new ApiException(ErrorCode.NOT_FOUND, "loan_products not found");
        }

        Object productObj = loanProducts.get(loanType.trim());
        if (!(productObj instanceof Map<?, ?> product)) {
            throw new ApiException(ErrorCode.NOT_FOUND, "loan_type not found");
        }

        Object validationsObj = product.get("validations");
        if (validationsObj == null) {
            throw new ApiException(ErrorCode.NOT_FOUND, "validations not found for loan_type");
        }

        try {
            return objectMapper.convertValue(validationsObj, LoanValidationsDto.class);
        } catch (IllegalArgumentException ex) {
            throw new ApiException(ErrorCode.VALIDATION_ERROR, "Invalid validations format");
        }
    }
}