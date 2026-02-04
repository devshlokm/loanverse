
// dto/common/ApiResponse.java
package com.tcs.ilp.loanverse.dto.common;

public record ApiResponse<T>(boolean success, String message, T data) {
    public static <T> ApiResponse<T> ok(T data) { return new ApiResponse<>(true, null, data); }
    public static <T> ApiResponse<T> msg(String message) { return new ApiResponse<>(true, message, null); }
    public static <T> ApiResponse<T> error(String message) { return new ApiResponse<>(false, message, null); }
}
