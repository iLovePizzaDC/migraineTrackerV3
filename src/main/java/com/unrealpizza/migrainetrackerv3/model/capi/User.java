package com.unrealpizza.migrainetrackerv3.model.capi;

public interface User {
    String getEmail();

    void setEmail(String email);

    boolean isSelf();

    void setSelf(boolean self);
}
