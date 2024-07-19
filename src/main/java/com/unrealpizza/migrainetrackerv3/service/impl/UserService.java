package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.dao.impl.UserCollector;
import com.unrealpizza.migrainetrackerv3.dao.impl.UserInserter;
import com.unrealpizza.migrainetrackerv3.model.impl.DbUserVo;

public class UserService {

    private final String GOOGLE_USER_ID;
    private String email;
    private String lastName;
    private String firstName;

    public UserService(String googleUserId) {

        this.GOOGLE_USER_ID = googleUserId;
    }

    public UserService(String googleUserId, String email, String lastName, String firstName) {

        this.GOOGLE_USER_ID = googleUserId;
        this.email = email;
        this.lastName = lastName;
        this.firstName = firstName;
    }

    public DbUserVo collectUser() {

        UserCollector userCollector = new UserCollector();

        return userCollector.getUser(GOOGLE_USER_ID);
    }

    public void updateUser() {

        UserCollector userCollector = new UserCollector();
        DbUserVo user = userCollector.getUser(GOOGLE_USER_ID);
        UserInserter userInserter;

        if (user != null) {

            if (GOOGLE_USER_ID.equals(user.getGoogleUserId())) {

                userInserter = new UserInserter(GOOGLE_USER_ID);
                userInserter.updateLastLoginDate();
            } else {

                insertUser(user.getEmail(), user.getLastName(), user.getFirstName());
            }
        } else {

            insertUser(email, lastName, firstName);
        }
    }

    private void insertUser(String email, String lastName, String firstName) {

        UserInserter userInserter = new UserInserter(GOOGLE_USER_ID, email, lastName, firstName);
        userInserter.insertUser();
    }
}
