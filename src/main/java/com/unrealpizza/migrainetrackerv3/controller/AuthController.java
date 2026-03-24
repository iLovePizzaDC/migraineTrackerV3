package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.dao.impl.UserCollector;
import com.unrealpizza.migrainetrackerv3.service.impl.SessionService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.beans.factory.annotation.Value;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Value("${spring.profiles.active:dev}")
    private String activeProfile;

    @Value("${google.client.id}")
    private String clientId;

    @Value("${google.client.secret}")
    private String clientSecret;

    @Value("${google.redirect.uri.dev}")
    private String redirectUriDev;

    @Value("${google.redirect.uri.prod}")
    private String redirectUriProd;

    private final RestTemplate restTemplate = new RestTemplate();
    private final SessionService sessionService;
    private final UserCollector userCollector;

    public AuthController(SessionService sessionService, UserCollector userCollector) {
        this.sessionService = sessionService;
        this.userCollector = userCollector;
    }

    private String getRedirectUri() {
        return "prod".equalsIgnoreCase(activeProfile)
                ? redirectUriProd
                : redirectUriDev;
    }

    @PostMapping("/google")
    public ResponseEntity<?> googleLogin(
            @RequestBody Map<String, String> body,
            HttpServletResponse response) {

        String code = body.get("code");
        if (code == null || code.isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("code", code);
        params.add("client_id", clientId);
        params.add("client_secret", clientSecret);
        params.add("redirect_uri", getRedirectUri());
        params.add("grant_type", "authorization_code");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        ResponseEntity<Map<String, Object>> tokenResponseEntity = restTemplate.exchange(
                "https://oauth2.googleapis.com/token",
                HttpMethod.POST,
                new HttpEntity<>(params, headers),
                new ParameterizedTypeReference<>() {}
        );

        Map<String, Object> tokenResponse = tokenResponseEntity.getBody();
        if (tokenResponse == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String accessToken = (String) tokenResponse.get("access_token");
        String refreshToken = (String) tokenResponse.get("refresh_token");

        HttpHeaders userHeaders = new HttpHeaders();
        userHeaders.setBearerAuth(accessToken);

        ResponseEntity<Map<String, Object>> userInfoResponse = restTemplate.exchange(
                "https://www.googleapis.com/oauth2/v2/userinfo",
                HttpMethod.GET,
                new HttpEntity<>(userHeaders),
                new ParameterizedTypeReference<>() {
                }
        );

        Map<String, Object> user = userInfoResponse.getBody();
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String googleUserId = (String) user.get("id");
        Optional<Integer> userId = userCollector.getUserIdByGoogleUserId(googleUserId);

        if (userId.isPresent()) {
            String sessionId = UUID.randomUUID().toString();
            sessionService.store(
                    sessionId,
                    accessToken,
                    refreshToken,
                    googleUserId,
                    userId.get(),
                    user
            );

            ResponseCookie cookie = ResponseCookie.from("MT_session", sessionId)
                    .httpOnly(true)
                    .secure(true)
                    .sameSite("None")
                    .path("/")
                    .maxAge(60L * 60L * 24L * 30L)
                    .build();

            response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
            return ResponseEntity.ok(Map.of("user", user));
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(
            @CookieValue(value = "MT_session", required = false) String sessionId) {

        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        var session = sessionService.get(sessionId);
        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Map<String, Object> me = session.user();
        return ResponseEntity.ok(me);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response,
                                    @CookieValue(value = "MT_session", required = false) String sessionId) {

        if (sessionId != null) {
            sessionService.remove(sessionId);
        }

        ResponseCookie delete = ResponseCookie.from("MT_session", "")
                .path("/")
                .httpOnly(true)
                .secure(true)
                .sameSite("None")
                .maxAge(0)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, delete.toString());

        return ResponseEntity.ok().build();
    }
}
