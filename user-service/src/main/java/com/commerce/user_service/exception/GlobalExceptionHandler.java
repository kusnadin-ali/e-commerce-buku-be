package com.commerce.user_service.exception;

import com.commerce.user_service.dto.CommonResponse;
import com.commerce.user_service.utils.ResponseUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(Exception.class)
    public ResponseEntity<CommonResponse> handleException(Exception e){
        return ResponseUtil.failed("Internal Server Error: "+ e.getMessage());
    }
}
