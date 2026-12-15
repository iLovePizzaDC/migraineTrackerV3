package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.dao.GoogleTokenCollector;
import com.unrealpizza.migrainetrackerv3.dto.GoogleTokenDto;
import com.unrealpizza.migrainetrackerv3.dto.GoogleTokenResponseDto;
import com.unrealpizza.migrainetrackerv3.exception.GoogleTokenExpiredException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpStatusCodeException;
import org.springframework.web.client.RestTemplate;

import java.util.logging.Level;
import java.util.logging.Logger;

@Service
public class GoogleTokenService {

    private static final Logger LOGGER = Logger.getLogger(GoogleTokenService.class.getName());

    private final GoogleTokenCollector googleTokenCollector;
    private final RestTemplate restTemplate;

    @Value("${google.client.id}")
    private String clientId;

    @Value("${google.client.secret}")
    private String clientSecret;

    public GoogleTokenService(GoogleTokenCollector googleTokenCollector) {
        this(googleTokenCollector, new RestTemplate());
    }

    GoogleTokenService(GoogleTokenCollector googleTokenCollector, RestTemplate restTemplate) {
        this.googleTokenCollector = googleTokenCollector;
        this.restTemplate = restTemplate;
    }

    public String getValidAccessToken(Integer userId) {
        GoogleTokenDto token = googleTokenCollector.get(userId);

        if (token == null) {
            throw new GoogleTokenExpiredException("No Google token stored for user " + userId);
        }

        if (!token.isExpired()) {
            return token.getAccessToken();
        }

        if (token.getRefreshToken() == null || token.getRefreshToken().isBlank()) {
            throw new GoogleTokenExpiredException("No Google refresh token stored for user " + userId);
        }

        refresh(token);
        googleTokenCollector.save(token);

        return token.getAccessToken();
    }

    private void refresh(GoogleTokenDto token) {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("client_id", clientId);
        params.add("client_secret", clientSecret);
        params.add("refresh_token", token.getRefreshToken());
        params.add("grant_type", "refresh_token");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        ResponseEntity<GoogleTokenResponseDto> response;
        try {
            response = restTemplate.exchange(
                    "https://oauth2.googleapis.com/token",
                    HttpMethod.POST,
                    new HttpEntity<>(params, headers),
                    GoogleTokenResponseDto.class
            );
        } catch (HttpStatusCodeException ex) {
            if (requiresReauthentication(ex)) {
                LOGGER.log(Level.INFO, "Google refused to refresh the access token: {0}", ex.getStatusCode());
                throw new GoogleTokenExpiredException("Google refused to refresh the access token", ex);
            }
            throw ex;
        }

        GoogleTokenResponseDto body = response.getBody();

        if (body == null || body.getAccessToken() == null || body.getExpiresIn() <= 0) {
            throw new GoogleTokenExpiredException("Google token endpoint returned an unusable access token");
        }

        token.setAccessToken(body.getAccessToken());

        token.setExpiresAt(
                System.currentTimeMillis()
                        + body.getExpiresIn() * 1000
        );
    }

    private boolean requiresReauthentication(HttpStatusCodeException ex) {
        String body = ex.getResponseBodyAsString().toLowerCase();

        return ex.getStatusCode().value() == 401
                || body.contains("invalid_grant")
                || body.contains("invalid_token")
                || body.contains("token has been expired")
                || body.contains("token has been revoked");
    }
}
