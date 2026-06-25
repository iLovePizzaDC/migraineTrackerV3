package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.dto.GoogleTokenResponseDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class GoogleOAuthService {

    private static final String TOKEN_ENDPOINT =
            "https://oauth2.googleapis.com/token";

    private static final String USERINFO_ENDPOINT =
            "https://www.googleapis.com/oauth2/v2/userinfo";

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${google.client.id}")
    private String clientId;

    @Value("${google.client.secret}")
    private String clientSecret;

    @Value("${google.redirect.uri}")
    private String redirectUri;

    public GoogleTokenResponseDto exchangeCodeForTokens(String code) {

        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();

        params.add("code", code);
        params.add("client_id", clientId);
        params.add("client_secret", clientSecret);
        params.add("redirect_uri", redirectUri);
        params.add("grant_type", "authorization_code");

        return postForm(params);
    }

    public GoogleTokenResponseDto refreshAccessToken(String refreshToken) {

        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();

        params.add("client_id", clientId);
        params.add("client_secret", clientSecret);
        params.add("refresh_token", refreshToken);
        params.add("grant_type", "refresh_token");

        GoogleTokenResponseDto response = postForm(params);

        if (response == null || response.getAccessToken() == null) {
            return null;
        }

        return response;
    }

    public Map<String, Object> fetchUserInfo(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);

        ResponseEntity<Map<String, Object>> response =
                restTemplate.exchange(
                        USERINFO_ENDPOINT,
                        HttpMethod.GET,
                        new HttpEntity<>(headers),
                        new ParameterizedTypeReference<>() {
                        }
                );

        return response.getBody();
    }

    private GoogleTokenResponseDto postForm(
            MultiValueMap<String, String> params
    ) {

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        ResponseEntity<GoogleTokenResponseDto> response =
                restTemplate.exchange(
                        TOKEN_ENDPOINT,
                        HttpMethod.POST,
                        new HttpEntity<>(params, headers),
                        GoogleTokenResponseDto.class
                );

        return response.getBody();
    }
}