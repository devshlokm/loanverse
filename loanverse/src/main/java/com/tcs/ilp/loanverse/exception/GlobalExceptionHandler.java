//package com.tcs.ilp.loanverse.exception;
//
//import com.tcs.ilp.loanverse.dto.*;
//import org.springframework.http.*;
//import org.springframework.web.bind.MethodArgumentNotValidException;
//import org.springframework.web.bind.annotation.*;
//
//@RestControllerAdvice
//public class GlobalExceptionHandler {
//    @ExceptionHandler(ApiException.class)
//    public ResponseEntity<ApiResponse<Void>> api(ApiException ex) {
//        HttpStatus status = switch (ex.getCode()) {
//            case UNAUTHORIZED -> HttpStatus.UNAUTHORIZED;
//            case NOT_FOUND -> HttpStatus.NOT_FOUND;
//            case SERVER_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
//            default -> HttpStatus.BAD_REQUEST;
//        };
//        return ResponseEntity.status(status).body(ApiResponse.error(ex.getCode().name(), ex.getMessage()));
//    }
//
//    @ExceptionHandler(MethodArgumentNotValidException.class)
//    public ResponseEntity<ApiResponse<Void>> validation(MethodArgumentNotValidException ex) {
//        String msg = ex.getBindingResult().getAllErrors().stream().findFirst().map(e->e.getDefaultMessage()).orElse("Validation error");
//        return ResponseEntity.badRequest().body(ApiResponse.error(ErrorCode.VALIDATION_ERROR.name(), msg));
//    }
//
//    @ExceptionHandler(Exception.class)
//    public ResponseEntity<ApiResponse<Void>> generic(Exception ex) {
//        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                .body(ApiResponse.error(ErrorCode.SERVER_ERROR.name(), "Unexpected error"));
//    }
//}



package com.tcs.ilp.loanverse.exception;

import com.tcs.ilp.loanverse.dto.ApiResponse;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiResponse<Void>> api(ApiException ex) {
        HttpStatus status = switch (ex.getCode()) {
            case UNAUTHORIZED -> HttpStatus.UNAUTHORIZED;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case SERVER_ERROR -> HttpStatus.INTERNAL_SERVER_ERROR;
            default -> HttpStatus.BAD_REQUEST;
        };
        return ResponseEntity.status(status)
                .body(ApiResponse.error(ex.getCode().name(), ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> validation(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult()
                .getAllErrors()
                .stream()
                .findFirst()
                .map(e -> e.getDefaultMessage())
                .orElse("Validation error");
        return ResponseEntity.badRequest()
                .body(ApiResponse.error(ErrorCode.VALIDATION_ERROR.name(), msg));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> generic(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error(ErrorCode.SERVER_ERROR.name(), "Unexpected error"));
    }
}
