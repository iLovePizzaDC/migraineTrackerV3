package com.unrealpizza.migrainetrackerv3.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(GoogleTokenExpiredException.class)
    public ResponseEntity<Map<String, String>> handleGoogleTokenExpired() {

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                        "error", "GOOGLE_TOKEN_EXPIRED"
                ));
    }
}