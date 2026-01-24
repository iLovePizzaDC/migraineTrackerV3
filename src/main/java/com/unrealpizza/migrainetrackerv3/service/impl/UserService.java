package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.dao.impl.UserCollector;
import com.unrealpizza.migrainetrackerv3.dao.impl.UserInserter;
import com.unrealpizza.migrainetrackerv3.model.impl.DbUserVo;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {
    private final UserCollector userCollector;
    private final UserInserter userInserter;

    public UserService(UserCollector userCollector, UserInserter userInserter) {
        this.userCollector = userCollector;
        this.userInserter = userInserter;
    }

    public Optional<DbUserVo> collectUser(String googleUserId) {
        return userCollector.getUser(googleUserId);
    }

    public void updateUser(String googleUserId, String email, String lastName, String firstname) {
        userInserter.upsertUser(googleUserId, email, lastName, firstname);
    }

    public boolean collectPremiumStatus(String googleUserId) {
        return userCollector.getPremiumStatus(googleUserId);
    }

    public void togglePremium(String googleUserId) {
        boolean hasPremium = collectPremiumStatus(googleUserId);
        userInserter.updatePremiumStatus(googleUserId, hasPremium);
    }
}
