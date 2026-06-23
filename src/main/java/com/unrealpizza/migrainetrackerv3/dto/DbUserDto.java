package com.unrealpizza.migrainetrackerv3.dto;

import java.sql.Date;

public class DbUserDto {
    private final int id;
    private final String googleUserId;
    private final String email;
    private final String lastName;
    private final String firstName;
    private final Date userCreated;
    private final Date lastLogin;

    public DbUserDto(int id, String googleUserId, String email, String lastName, String firstName, Date userCreated, Date lastLogin) {
        this.id = id;
        this.googleUserId = googleUserId;
        this.email = email;
        this.lastName = lastName;
        this.firstName = firstName;
        this.userCreated = userCreated;
        this.lastLogin = lastLogin;
    }

    public int getId() {
        return id;
    }

    public String getGoogleUserId() {
        return googleUserId;
    }

    public String getEmail() {
        return email;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public Date getUserCreated() {
        return userCreated;
    }

    public Date getLastLogin() {
        return lastLogin;
    }
}
