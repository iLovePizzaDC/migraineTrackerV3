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
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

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
        GoogleTokenDto token = googleTokenCollector.get(userId);

        if (token == null) {
            throw new RuntimeException("No token found");
        }

        if (token.isExpired()) {
            refresh(token);
            googleTokenCollector.save(token);
        }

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

        try {
            ResponseEntity<GoogleTokenResponseDto> response =
                    restTemplate.exchange(
                            "https://oauth2.googleapis.com/token",
                            HttpMethod.POST,
                            new HttpEntity<>(params, headers),
                            GoogleTokenResponseDto.class
                    );

            GoogleTokenResponseDto body = response.getBody();

            if (body == null) {

                throw new IllegalStateException("Google token endpoint returned empty response");
            }

            if (body.getAccessToken() == null || body.getExpiresIn() <= 0) {

                throw new IllegalStateException("Google token endpoint returned invalid response");
            }

            token.setAccessToken(body.getAccessToken());
            token.setExpiresAt(System.currentTimeMillis() + body.getExpiresIn() * 1000);
        } catch (HttpClientErrorException.BadRequest e) {

            if (e.getResponseBodyAsString().contains("invalid_grant")) {

                throw new GoogleTokenExpiredException("Google refresh token expired or revoked");
            }

            throw e;
        }
    }
}
