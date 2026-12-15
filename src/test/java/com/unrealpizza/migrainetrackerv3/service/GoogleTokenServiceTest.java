package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.dao.GoogleTokenCollector;
import com.unrealpizza.migrainetrackerv3.dto.GoogleTokenDto;
import com.unrealpizza.migrainetrackerv3.dto.GoogleTokenResponseDto;
import com.unrealpizza.migrainetrackerv3.exception.GoogleTokenExpiredException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class GoogleTokenServiceTest {

    private GoogleTokenCollector googleTokenCollector;
    private RestTemplate restTemplate;
    private GoogleTokenService googleTokenService;

    @BeforeEach
    void setUp() {
        googleTokenCollector = mock(GoogleTokenCollector.class);
        restTemplate = mock(RestTemplate.class);
        googleTokenService = new GoogleTokenService(googleTokenCollector, restTemplate);
        ReflectionTestUtils.setField(googleTokenService, "clientId", "client");
        ReflectionTestUtils.setField(googleTokenService, "clientSecret", "secret");
    }

    @Test
    void returnsStoredAccessTokenWhenItIsStillValid() {
        GoogleTokenDto token = token("access", "refresh", System.currentTimeMillis() + 600_000);
        when(googleTokenCollector.get(1)).thenReturn(token);

        String accessToken = googleTokenService.getValidAccessToken(1);

        assertEquals("access", accessToken);
        verifyNoInteractions(restTemplate);
    }

    @Test
    void missingStoredTokenRequiresSignInAgain() {
        when(googleTokenCollector.get(1)).thenReturn(null);

        assertThrows(GoogleTokenExpiredException.class, () -> googleTokenService.getValidAccessToken(1));
    }

    @Test
    void rejectedRefreshTokenRequiresSignInAgain() {
        GoogleTokenDto token = token("expired", "refresh", 0);
        when(googleTokenCollector.get(1)).thenReturn(token);
        when(restTemplate.exchange(
                eq("https://oauth2.googleapis.com/token"),
                eq(HttpMethod.POST),
                any(),
                eq(GoogleTokenResponseDto.class)
        )).thenThrow(HttpClientErrorException.create(
                HttpStatus.BAD_REQUEST,
                "Bad Request",
                HttpHeaders.EMPTY,
                "{\"error\":\"invalid_grant\"}".getBytes(StandardCharsets.UTF_8),
                StandardCharsets.UTF_8
        ));

        assertThrows(GoogleTokenExpiredException.class, () -> googleTokenService.getValidAccessToken(1));
        verify(googleTokenCollector, never()).save(any());
    }

    @Test
    void temporaryGoogleFailureIsNotTreatedAsAnExpiredToken() {
        GoogleTokenDto token = token("expired", "refresh", 0);
        when(googleTokenCollector.get(1)).thenReturn(token);
        when(restTemplate.exchange(
                eq("https://oauth2.googleapis.com/token"),
                eq(HttpMethod.POST),
                any(),
                eq(GoogleTokenResponseDto.class)
        )).thenThrow(HttpServerErrorException.create(
                HttpStatus.BAD_GATEWAY,
                "Bad Gateway",
                HttpHeaders.EMPTY,
                "unavailable".getBytes(StandardCharsets.UTF_8),
                StandardCharsets.UTF_8
        ));

        assertThrows(HttpServerErrorException.class, () -> googleTokenService.getValidAccessToken(1));
        verify(googleTokenCollector, never()).save(any());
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
