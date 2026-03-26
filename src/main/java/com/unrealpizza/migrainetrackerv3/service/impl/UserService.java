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

    public Optional<DbUserVo> collectUser(Integer userId) {
        return userCollector.getUser(userId);
    }

    public void updateUser(Integer userId, String email, String lastName, String firstname) {
        Optional<String> googleUserId = userCollector.getGoogleUserIdByUserId(userId);
        googleUserId.ifPresent(googleId -> userInserter.upsertUser(userId, googleId, email, lastName, firstname));
    }

    public boolean collectPremiumStatus(Integer userId) {
        return userCollector.getPremiumStatus(userId);
    }

    public void togglePremium(Integer userId) {
        boolean hasPremium = collectPremiumStatus(userId);
        userInserter.updatePremiumStatus(userId, hasPremium);
    }
}
