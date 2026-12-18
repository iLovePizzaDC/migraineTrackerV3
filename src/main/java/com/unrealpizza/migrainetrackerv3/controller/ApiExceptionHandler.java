package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.exception.EventNotStoredException;
import com.unrealpizza.migrainetrackerv3.exception.GoogleTokenExpiredException;
import com.unrealpizza.migrainetrackerv3.exception.InvalidRequestException;
import com.unrealpizza.migrainetrackerv3.service.AuthCookieService;
import com.unrealpizza.migrainetrackerv3.service.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger LOGGER = Logger.getLogger(ApiExceptionHandler.class.getName());

    private final SessionService sessionService;
    private final AuthCookieService authCookieService;

    public ApiExceptionHandler(SessionService sessionService, AuthCookieService authCookieService) {
        this.sessionService = sessionService;
        this.authCookieService = authCookieService;
    }

    @ExceptionHandler(GoogleTokenExpiredException.class)
    public ResponseEntity<Map<String, String>> handleGoogleTokenExpired(
            GoogleTokenExpiredException ex,
            HttpServletRequest request) {

        LOGGER.log(Level.INFO, "Google token rejected, ending session: {0}", ex.getMessage());

        String sessionId = AuthCookieService.read(request, AuthCookieService.SESSION_COOKIE);
        if (sessionId != null && !sessionId.isBlank()) {
            sessionService.remove(sessionId);
        }

        return new ResponseEntity<>(
                Map.of("error", GoogleTokenExpiredException.ERROR_CODE),
                authCookieService.expiredCookieHeaders(),
                HttpStatus.UNAUTHORIZED
        );
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<String> handleInvalidRequest(InvalidRequestException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }

    @ExceptionHandler(EventNotStoredException.class)
    public ResponseEntity<String> handleEventNotStored(EventNotStoredException ex) {
        LOGGER.log(Level.WARNING, ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.getMessage());
    }
}
