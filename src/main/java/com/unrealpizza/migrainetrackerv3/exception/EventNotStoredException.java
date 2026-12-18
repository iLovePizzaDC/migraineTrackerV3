package com.unrealpizza.migrainetrackerv3.exception;

public class EventNotStoredException extends RuntimeException {

    public EventNotStoredException() {
        super("Migraine event was not created");
    }
}
