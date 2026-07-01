package com.unrealpizza.migrainetrackerv3.exception;

public class GoogleTokenExpiredException extends RuntimeException {

    public GoogleTokenExpiredException(String message) {
        super(message);
    }
}