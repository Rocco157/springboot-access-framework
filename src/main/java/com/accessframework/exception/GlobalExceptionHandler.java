package com.accessframework.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handle(RuntimeException ex) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        if (ex.getMessage().contains("non trovata")) status = HttpStatus.NOT_FOUND;
        if (ex.getMessage().contains("già esistente")) status = HttpStatus.CONFLICT;
        if (ex.getMessage().contains("Nessun UserProfile")) status = HttpStatus.FORBIDDEN;

        return ResponseEntity.status(status).body(Map.of("error", ex.getMessage()));
    }
}