package com.unrealpizza.migrainetrackerv3.exception;

public class GoogleTokenExpiredException extends RuntimeException {

    public static final String ERROR_CODE = "GOOGLE_TOKEN_EXPIRED";

    public GoogleTokenExpiredException(String message) {
        super(message);
    }

    public GoogleTokenExpiredException(String message, Throwable cause) {
        super(message, cause);
    }
}
