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

    private Map<String, Object> mapUser(DbUserVo user) {
        return Map.of(
            "user", Map.of(
                "id", user.getId(),
                "email", user.getEmail(),
                "family_name", user.getLastName(),
                "given_name", user.getFirstName(),
                "name", user.getFirstName() + " " + user.getLastName()
            )
        );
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
                new ParameterizedTypeReference<>() {}
        );

        Map<String, Object> user = userInfoResponse.getBody();
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String googleUserId = (String) user.get("id");
        Optional<Integer> userId = userCollector.getUserIdByGoogleUserId(googleUserId);

        DbUserVo dbUser;
        if (userId.isPresent()) {
            dbUser = userCollector.getUser(userId.get()).orElseThrow();
        } else {
            String email = (String) user.get("email");
            String firstName = (String) user.get("given_name");
            String lastName = (String) user.get("family_name");

            userInserter.upsertUser(null, googleUserId, email, lastName, firstName);
            dbUser = userCollector.getUserIdByGoogleUserId(googleUserId)
                    .flatMap(userCollector::getUser)
                    .orElseThrow();
        }

        userInserter.updateUserLastLoginDate(dbUser.getId());

        GoogleTokenVo token = new GoogleTokenVo();
        token.setUserId(dbUser.getId());
        token.setAccessToken(accessToken);

        if (refreshToken != null) {
            token.setRefreshToken(refreshToken);
        }

        token.setExpiresAt(System.currentTimeMillis() + ((Number) tokenResponse.get("expires_in")).longValue() * 1000);

        googleTokenCollector.save(token);

        String sessionId = UUID.randomUUID().toString();
        sessionService.store(sessionId, dbUser.getId());

        ResponseCookie cookie = ResponseCookie.from("MT_session", sessionId)
                .httpOnly(true)
                .secure(true)
                .sameSite("Lax")
                .path("/")
                .maxAge(60L * 60L * 24L * 30L)
                .build();

        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        return ResponseEntity.ok(mapUser(dbUser));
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

        Optional<DbUserVo> user = userCollector.getUser(userId);
        return user
            .map(this::mapUser)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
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
