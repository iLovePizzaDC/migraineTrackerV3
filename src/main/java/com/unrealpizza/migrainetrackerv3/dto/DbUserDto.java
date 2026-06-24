package com.unrealpizza.migrainetrackerv3.dto;

import java.sql.Date;

public record DbUserDto(
        int id,
        String googleUserId,
        String email,
        String lastName,
        String firstName,
        Date userCreated,
        Date lastLogin
) {
}
