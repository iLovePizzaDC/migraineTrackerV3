package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.repository.GoogleTokenRepository;
import com.unrealpizza.migrainetrackerv3.dto.GoogleTokenDto;
import com.unrealpizza.migrainetrackerv3.dto.GoogleTokenResponseDto;
import com.unrealpizza.migrainetrackerv3.exception.GoogleTokenExpiredException;
import org.springframework.stereotype.Service;

import java.util.logging.Level;
import java.util.logging.Logger;

@Service
public class GoogleTokenService {

    private static final Logger LOGGER = Logger.getLogger(GoogleTokenService.class.getName());

    private final GoogleTokenRepository googleTokenRepository;
    private final GoogleOAuthService googleOAuthService;

    public GoogleTokenService(GoogleTokenRepository googleTokenRepository, GoogleOAuthService googleOAuthService) {
        this.googleTokenRepository = googleTokenRepository;
        this.googleOAuthService = googleOAuthService;
    }

    public void store(int userId, GoogleTokenResponseDto tokenResponse) {
        save(userId, tokenResponse.hasRefreshToken() ? tokenResponse.getRefreshToken() : null, tokenResponse);
    }

    public GoogleTokenResponseDto refresh(int userId, String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new GoogleTokenExpiredException("No Google refresh token for user " + userId);
        }

        GoogleTokenResponseDto refreshed = googleOAuthService.refreshAccessToken(refreshToken);
        String storedRefreshToken = refreshed.hasRefreshToken() ? refreshed.getRefreshToken() : refreshToken;
        save(userId, storedRefreshToken, refreshed);
        LOGGER.log(Level.INFO, "Refreshed Google access token for user {0}", userId);

        return refreshed;
    }

    public String getValidAccessToken(Integer userId) {
        GoogleTokenDto token = googleTokenRepository.get(userId);

        if (token == null) {
            throw new GoogleTokenExpiredException("No Google token stored for user " + userId);
        }

        if (!token.isExpired()) {
            return token.getAccessToken();
        }

        return refresh(userId, token.getRefreshToken()).getAccessToken();
    }

    private void save(int userId, String refreshToken, GoogleTokenResponseDto tokenResponse) {
        GoogleTokenDto token = new GoogleTokenDto();
        token.setUserId(userId);
        token.setAccessToken(tokenResponse.getAccessToken());
        token.setRefreshToken(refreshToken);
        token.setExpiresAt(System.currentTimeMillis() + tokenResponse.getExpiresIn() * 1000);
        googleTokenRepository.save(token);
    }
}
