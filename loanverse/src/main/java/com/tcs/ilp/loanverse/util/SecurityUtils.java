
package com.tcs.ilp.loanverse.util;

import com.tcs.ilp.loanverse.exception.ApiException;
import com.tcs.ilp.loanverse.exception.ErrorCode;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {
    private SecurityUtils(){}

    public static Long currentUserIdOrThrow() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "Unauthorized");
        }
        try {
            return Long.valueOf(String.valueOf(auth.getPrincipal()));
        } catch (NumberFormatException e) {
            throw new ApiException(ErrorCode.UNAUTHORIZED, "Unauthorized");
        }
    }
}
