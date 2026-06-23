package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.dao.impl.GoogleTokenCollector;
import com.unrealpizza.migrainetrackerv3.dao.impl.UserCollector;
import com.unrealpizza.migrainetrackerv3.dao.impl.UserInserter;
import com.unrealpizza.migrainetrackerv3.model.capi.DbUser;
import com.unrealpizza.migrainetrackerv3.model.capi.GoogleToken;
import com.unrealpizza.migrainetrackerv3.model.capi.GoogleTokenResponse;
import com.unrealpizza.migrainetrackerv3.model.impl.GoogleTokenVo;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class AuthUserService {

    private final UserCollector userCollector;
    private final UserInserter userInserter;
    private final GoogleTokenCollector googleTokenCollector;

    public AuthUserService(UserCollector userCollector, UserInserter userInserter, GoogleTokenCollector googleTokenCollector) {
        this.userCollector = userCollector;
        this.userInserter = userInserter;
        this.googleTokenCollector = googleTokenCollector;
    }

    public DbUser findOrCreateUser(Map<String, Object> googleProfile) {
        String googleUserId = (String) googleProfile.get("id");
        Optional<Integer> existingUserId = userCollector.getUserIdByGoogleUserId(googleUserId);

        DbUser user;
        if (existingUserId.isPresent()) {
            user = userCollector.getUser(existingUserId.get()).orElseThrow();
        } else {
            String email = (String) googleProfile.get("email");
            String firstName = (String) googleProfile.get("given_name");
            String lastName = (String) googleProfile.get("family_name");

            int newUserId = userInserter.upsertUser(null, googleUserId, email, lastName, firstName);
            user = userCollector.getUser(newUserId).orElseThrow();
        }

        userInserter.updateUserLastLoginDate(user.getId());
        return user;
    }

    public Optional<DbUser> findById(int userId) {
        return userCollector.getUser(userId);
    }

    public void touchLastLogin(int userId) {
        userInserter.updateUserLastLoginDate(userId);
    }

    public void saveInitialTokens(int userId, GoogleTokenResponse tokenResponse) {
        GoogleToken token = new GoogleTokenVo();
        token.setUserId(userId);
        token.setAccessToken(tokenResponse.getAccessToken());

        if (tokenResponse.hasRefreshToken()) {
            token.setRefreshToken(tokenResponse.getRefreshToken());
        }

        token.setExpiresAt(System.currentTimeMillis() + tokenResponse.getExpiresIn() * 1000);
        googleTokenCollector.save(token);
    }

    public void saveRefreshedToken(int userId, String refreshTokenUsed, GoogleTokenResponse tokenResponse) {
        GoogleToken token = new GoogleTokenVo();
        token.setUserId(userId);
        token.setAccessToken(tokenResponse.getAccessToken());
        token.setRefreshToken(refreshTokenUsed);
        token.setExpiresAt(System.currentTimeMillis() + tokenResponse.getExpiresIn() * 1000);
        googleTokenCollector.save(token);
    }
}