package com.tcs.ilp.loanverse.dto;

import lombok.*;

@Data @AllArgsConstructor @NoArgsConstructor @Builder
public class ApiResponse<T> {
    private boolean success;
    private T data;
    private String message;
    private ErrorResponse error;

    public static <T> ApiResponse<T> ok(T data, String msg) {
        return ApiResponse.<T>builder().success(true).data(data).message(msg).build();
    }
    public static <T> ApiResponse<T> error(String code, String msg) {
        return ApiResponse.<T>builder().success(false).error(new ErrorResponse(code, msg)).build();
    }
}
