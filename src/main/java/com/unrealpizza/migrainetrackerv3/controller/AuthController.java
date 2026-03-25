package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.dao.impl.GoogleTokenCollector;
import com.unrealpizza.migrainetrackerv3.dao.impl.UserCollector;
import com.unrealpizza.migrainetrackerv3.dao.impl.UserInserter;
import com.unrealpizza.migrainetrackerv3.model.impl.DbUserVo;
import com.unrealpizza.migrainetrackerv3.model.impl.GoogleTokenVo;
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
    private final UserInserter userInserter;
    private final GoogleTokenCollector googleTokenCollector;

    public AuthController(SessionService sessionService, UserCollector userCollector, UserInserter userInserter, GoogleTokenCollector googleTokenCollector) {
        this.sessionService = sessionService;
        this.userCollector = userCollector;
        this.userInserter = userInserter;
        this.googleTokenCollector = googleTokenCollector;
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
        if (tokenResponse == null || tokenResponse.get("access_token") == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Object accessTokenObj = tokenResponse.get("access_token");
        if (!(accessTokenObj instanceof String accessToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String refreshToken = (String) tokenResponse.get("refresh_token");

        HttpHeaders userHeaders = new HttpHeaders();
        userHeaders.setBearerAuth(accessToken);

        ResponseEntity<Map<String, Object>> userInfoResponse = restTemplate.exchange(
                "https://www.googleapis.com/oauth2/v2/userinfo",
                HttpMethod.GET,
                new HttpEntity<>(userHeaders),
                new ParameterizedTypeReference<>() {}
        );

        Map<String, Object> user = userInfoResponse.getBody();
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String googleUserId = (String) user.get("id");
        String email = (String) user.get("email");

        if (googleUserId == null || email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Optional<Integer> userIdOpt = userCollector.getUserIdByGoogleUserId(googleUserId);
        Integer userId = userIdOpt.orElseGet(() -> userInserter.insertNewUser(
                googleUserId,
                (String) user.get("email"),
                (String) user.get("family_name"),
                (String) user.get("given_name")
        ));

        userInserter.updateUserLastLoginDate(userId);

        GoogleTokenVo token = new GoogleTokenVo();
        token.setUserId(userId);
        token.setAccessToken(accessToken);

        if (refreshToken != null) {
            token.setRefreshToken(refreshToken);
        }

        token.setExpiresAt(System.currentTimeMillis() + ((Number) tokenResponse.get("expires_in")).longValue() * 1000);

        googleTokenCollector.save(token);

        String sessionId = UUID.randomUUID().toString();
        sessionService.store(sessionId, userId);

        ResponseCookie cookie = ResponseCookie.from("MT_session", sessionId)
                .httpOnly(true)
                .secure(true)
                .sameSite("Lax")
                .path("/")
                .maxAge(60L * 60L * 24L * 30L)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        DbUserVo dbUser = userCollector.getUser(userId)
                .orElseThrow(() -> new RuntimeException("User not found after login"));

        return ResponseEntity.ok(Map.of(
                "id", dbUser.getId(),
                "email", dbUser.getEmail(),
                "family_name", dbUser.getLastName(),
                "given_name", dbUser.getFirstName(),
                "name", dbUser.getFirstName() + " " + dbUser.getLastName()
        ));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(
            @CookieValue(value = "MT_session", required = false) String sessionId) {

        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Integer userId = sessionService.getUserId(sessionId);

        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        userInserter.updateUserLastLoginDate(userId);

        DbUserVo dbUser = userCollector.getUser(userId)
                .orElseThrow(() -> new RuntimeException("User not found after insert"));

        return ResponseEntity.ok(Map.of(
                "id", dbUser.getId(),
                "email", dbUser.getEmail(),
                "family_name", dbUser.getLastName(),
                "given_name", dbUser.getFirstName(),
                "name", dbUser.getFirstName() + " " + dbUser.getLastName()
        ));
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
                .sameSite("Lax")
                .maxAge(0)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, delete.toString());

        return ResponseEntity.ok().build();
    }
}
