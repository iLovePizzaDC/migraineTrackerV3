package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.repository.GoogleTokenRepository;
import com.unrealpizza.migrainetrackerv3.dto.GoogleTokenDto;
import com.unrealpizza.migrainetrackerv3.dto.GoogleTokenResponseDto;
import com.unrealpizza.migrainetrackerv3.exception.GoogleTokenExpiredException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class GoogleTokenServiceTest {

    private GoogleTokenRepository googleTokenRepository;
    private GoogleOAuthService googleOAuthService;
    private GoogleTokenService googleTokenService;

    @BeforeEach
    void setUp() {
        googleTokenRepository = mock(GoogleTokenRepository.class);
        googleOAuthService = mock(GoogleOAuthService.class);
        googleTokenService = new GoogleTokenService(googleTokenRepository, googleOAuthService);
    }

    @Test
    void returnsStoredAccessTokenWhenItIsStillValid() {
        when(googleTokenRepository.get(1)).thenReturn(token("access", "refresh", System.currentTimeMillis() + 600_000));

        assertEquals("access", googleTokenService.getValidAccessToken(1));
        verifyNoInteractions(googleOAuthService);
    }

    @Test
    void missingStoredTokenRequiresSignInAgain() {
        when(googleTokenRepository.get(1)).thenReturn(null);

        assertThrows(GoogleTokenExpiredException.class, () -> googleTokenService.getValidAccessToken(1));
        verifyNoInteractions(googleOAuthService);
    }

    @Test
    void expiredTokenIsRefreshedAndStored() {
        when(googleTokenRepository.get(1)).thenReturn(token("expired", "refresh", 0));
        when(googleOAuthService.refreshAccessToken("refresh"))
                .thenReturn(new GoogleTokenResponseDto("new-access", null, 3600));

        assertEquals("new-access", googleTokenService.getValidAccessToken(1));
        verify(googleTokenRepository).save(any(GoogleTokenDto.class));
    }

    @Test
    void rejectedRefreshTokenIsNotStored() {
        when(googleTokenRepository.get(1)).thenReturn(token("expired", "refresh", 0));
        when(googleOAuthService.refreshAccessToken("refresh"))
                .thenThrow(new GoogleTokenExpiredException("Google refused to refresh the access token"));

        assertThrows(GoogleTokenExpiredException.class, () -> googleTokenService.getValidAccessToken(1));
        verify(googleTokenRepository, never()).save(any());
    }

    private GoogleTokenDto token(String accessToken, String refreshToken, long expiresAt) {
        GoogleTokenDto token = new GoogleTokenDto();
        token.setUserId(1);
        token.setAccessToken(accessToken);
        token.setRefreshToken(refreshToken);
        token.setExpiresAt(expiresAt);
        return token;
    }
}
