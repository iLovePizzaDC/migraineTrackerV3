package com.unrealpizza.migrainetrackerv3.model.capi;

import java.sql.Date;

public interface DbUser {

    int getId();

    String getGoogleUserId();

    String getEmail();

    String getLastName();

    String getFirstName();

    java.sql.Date getUserCreated();

    Date getLastLogin();
}
