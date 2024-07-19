package com.unrealpizza.migrainetrackerv3.model.impl;

import com.unrealpizza.migrainetrackerv3.model.capi.DbUser;

import java.sql.Date;

public class DbUserVo implements DbUser {

    private final int id;
    private final String googleUserId;
    private final String email;
    private final String lastName;
    private final String firstName;
    private final Date userCreated;
    private final Date lastLogin;

    public DbUserVo(int id, String googleUserId, String email, String lastName, String firstName, Date userCreated, Date lastLogin) {

        this.id = id;
        this.googleUserId = googleUserId;
        this.email = email;
        this.lastName = lastName;
        this.firstName = firstName;
        this.userCreated = userCreated;
        this.lastLogin = lastLogin;
    }

    @Override
    public int getId() {

        return id;
    }

    @Override
    public String getGoogleUserId() {

        return googleUserId;
    }

    @Override
    public String getEmail() {

        return email;
    }

    @Override
    public String getLastName() {

        return lastName;
    }

    @Override
    public String getFirstName() {

        return firstName;
    }

    @Override
    public Date getUserCreated() {

        return userCreated;
    }

    @Override
    public Date getLastLogin() {

        return lastLogin;
    }
}
