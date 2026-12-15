package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.dto.GoogleTokenResponseDto;
import com.unrealpizza.migrainetrackerv3.exception.GoogleTokenExpiredException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

@Service
public class GoogleOAuthService {

    private static final Logger LOGGER = Logger.getLogger(GoogleOAuthService.class.getName());
    private static final String TOKEN_ENDPOINT = "https://oauth2.googleapis.com/token";
    private static final String USERINFO_ENDPOINT = "https://www.googleapis.com/oauth2/v2/userinfo";

    private final String clientId;
    private final String clientSecret;
    private final String redirectUri;
    private final WebClient webClient;

    @Autowired
    public GoogleOAuthService(
            @Value("${google.client.id}") String clientId,
            @Value("${google.client.secret}") String clientSecret,
            @Value("${google.redirect.uri}") String redirectUri) {
        this(clientId, clientSecret, redirectUri, WebClient.create());
    }

    GoogleOAuthService(String clientId, String clientSecret, String redirectUri, WebClient webClient) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.redirectUri = redirectUri;
        this.webClient = webClient;
    }

    public GoogleTokenResponseDto exchangeCodeForTokens(String code) {
        MultiValueMap<String, String> params = clientParams();
        params.add("code", code);
        params.add("redirect_uri", redirectUri);
        params.add("grant_type", "authorization_code");
        return postForm(params);
    }

    public GoogleTokenResponseDto refreshAccessToken(String refreshToken) {
        MultiValueMap<String, String> params = clientParams();
        params.add("refresh_token", refreshToken);
        params.add("grant_type", "refresh_token");

        try {
            GoogleTokenResponseDto response = postForm(params);
            if (response == null || response.getAccessToken() == null || response.getExpiresIn() <= 0) {
                throw new GoogleTokenExpiredException("Google token endpoint returned an unusable access token");
            }
            return response;
        } catch (WebClientResponseException ex) {
            if (requiresReauthentication(ex)) {
                LOGGER.log(Level.INFO, "Google refused to refresh the access token: {0}", ex.getStatusCode());
                throw new GoogleTokenExpiredException("Google refused to refresh the access token", ex);
            }
            throw ex;
        }
    }

    public Map<String, Object> fetchUserInfo(String accessToken) {
        return webClient.get()
                .uri(USERINFO_ENDPOINT)
                .headers(headers -> headers.setBearerAuth(accessToken))
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {
                })
                .block();
    }

    private MultiValueMap<String, String> clientParams() {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("client_id", clientId);
        params.add("client_secret", clientSecret);
        return params;
    }

    private GoogleTokenResponseDto postForm(MultiValueMap<String, String> params) {
        return webClient.post()
                .uri(TOKEN_ENDPOINT)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData(params))
                .retrieve()
                .bodyToMono(GoogleTokenResponseDto.class)
                .block();
    }

    private boolean requiresReauthentication(WebClientResponseException ex) {
        String body = ex.getResponseBodyAsString().toLowerCase();

        return ex.getStatusCode().value() == 401
                || body.contains("invalid_grant")
                || body.contains("invalid_token")
                || body.contains("token has been expired")
                || body.contains("token has been revoked");
    }
}
