package com.khustar.splitwise;

import java.util.Map;
import org.springframework.dao.*;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class ApiErrors {
    @ExceptionHandler(ApiException.class)
    ResponseEntity<Map<String,String>> business(ApiException e) {
        return ResponseEntity.status(e.status).body(Map.of("error",e.getMessage()));
    }
    @ExceptionHandler({MethodArgumentNotValidException.class,HttpMessageNotReadableException.class,
        MissingRequestHeaderException.class,MethodArgumentTypeMismatchException.class})
    ResponseEntity<Map<String,String>> invalid(Exception e) {
        return ResponseEntity.badRequest().body(Map.of("error","Invalid request body or parameter"));
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<Map<String,String>> conflict(DataIntegrityViolationException e) {
        return ResponseEntity.status(409).body(Map.of("error","Database constraint conflict"));
    }
    @ExceptionHandler({CannotAcquireLockException.class,QueryTimeoutException.class})
    ResponseEntity<Map<String,String>> busy(Exception e) {
        return ResponseEntity.status(503).header("Retry-After","1").body(Map.of("error","Retry with same idempotency key"));
    }
    @ExceptionHandler(ArithmeticException.class)
    ResponseEntity<Map<String,String>> overflow(ArithmeticException e) {
        return ResponseEntity.status(409).body(Map.of("error","Numeric limit exceeded"));
    }
}
