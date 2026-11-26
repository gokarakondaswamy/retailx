package com.retailx.orderservice.handler;

import com.retailx.common.dto.ApiResponse;
import com.retailx.orderservice.exception.IdempotencyConflictException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler({
            IdempotencyConflictException.class
    })
    public ResponseEntity<ApiResponse<Void>> handleConflict(
            RuntimeException exception) {

        ApiResponse<Void> response = new ApiResponse<>(false,exception.getMessage(), null );

        return ResponseEntity .status(HttpStatus.CONFLICT).body(response);
    }
}
