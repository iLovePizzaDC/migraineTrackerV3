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

        UserCollector userCollector = new UserCollector(GOOGLE_USER_ID);

        return userCollector.getUser();
    }

    public void updateUser() {

        UserCollector userCollector = new UserCollector(GOOGLE_USER_ID);
        DbUserVo user = userCollector.getUser();
        UserInserter userInserter;

        if (user != null && GOOGLE_USER_ID.equals(user.getGoogleUserId())) {

            userInserter = new UserInserter(GOOGLE_USER_ID);
            userInserter.updateLastLoginDate();

            return;
        }

        insertUser(email, lastName, firstName);
    }

    public boolean collectPremiumStatus() {

        UserCollector userCollector = new UserCollector(GOOGLE_USER_ID);

        return userCollector.getPremiumStatus();
    }

    public void togglePremium() {

        boolean hasPremium = collectPremiumStatus();
        UserInserter userInserter = new UserInserter(GOOGLE_USER_ID);
        userInserter.updatePremiumStatus(hasPremium);
    }

    private void insertUser(String email, String lastName, String firstName) {

        DbUserVo user = collectUser();

        if(user == null){

            UserInserter userInserter = new UserInserter(GOOGLE_USER_ID, email, lastName, firstName);
            userInserter.insertUser();
        }
    }
}
