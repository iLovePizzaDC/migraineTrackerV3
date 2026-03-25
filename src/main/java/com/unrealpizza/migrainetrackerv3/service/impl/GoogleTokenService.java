package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.dao.impl.GoogleTokenCollector;
import com.unrealpizza.migrainetrackerv3.model.impl.GoogleTokenVo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class GoogleTokenService {
    private final GoogleTokenCollector googleTokenCollector;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${google.client.id}")
    private String clientId;

    @Value("${google.client.secret}")
    private String clientSecret;

    public GoogleTokenService(GoogleTokenCollector googleTokenCollector) {
        this.googleTokenCollector = googleTokenCollector;
    }

    public String getValidAccessToken(Integer userId) {
        GoogleTokenVo token = googleTokenCollector.get(userId);

        if (token == null) {
            throw new RuntimeException("No token found");
        }

        if (token.isExpired()) {
            refresh(token);
            googleTokenCollector.save(token);
        }

        return token.getAccessToken();
    }

    private void refresh(GoogleTokenVo token) {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("client_id", clientId);
        params.add("client_secret", clientSecret);
        params.add("refresh_token", token.getRefreshToken());
        params.add("grant_type", "refresh_token");

        org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                "https://oauth2.googleapis.com/token",
                HttpMethod.POST,
                new HttpEntity<>(params, headers),
                new ParameterizedTypeReference<>() {}
        );

        Map<String, Object> body = response.getBody();

        if (body == null || body.get("access_token") == null) {
            throw new RuntimeException("Failed to refresh token");
        }

        if (token.getRefreshToken() == null) {
            throw new RuntimeException("No refresh token available");
        }

        token.setAccessToken((String) body.get("access_token"));
        token.setExpiresAt(System.currentTimeMillis() + ((Number) body.get("expires_in")).longValue() * 1000);
    }
}
