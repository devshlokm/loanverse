package com.tcs.ilp.loanverse.exception;

import lombok.Getter;

@Getter
public class ApiException extends RuntimeException {
    /**
     *
     */
    private static final long serialVersionUID = 1L;
    private final ErrorCode code;
    public ApiException(ErrorCode code, String msg) { super(msg); this.code = code; }
}
