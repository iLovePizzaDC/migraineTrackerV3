package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.dto.DbUserDto;
import com.unrealpizza.migrainetrackerv3.dto.GoogleTokenResponseDto;
import com.unrealpizza.migrainetrackerv3.service.impl.AuthCookieService;
import com.unrealpizza.migrainetrackerv3.service.impl.AuthUserService;
import com.unrealpizza.migrainetrackerv3.service.impl.GoogleOAuthService;
import com.unrealpizza.migrainetrackerv3.service.impl.SessionService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private static final Logger LOGGER = Logger.getLogger(AuthController.class.getName());

    private final GoogleOAuthService googleOAuthService;
    private final AuthUserService authUserService;
    private final AuthCookieService authCookieService;
    private final SessionService sessionService;

    public AuthController(GoogleOAuthService googleOAuthService,
                          AuthUserService authUserService,
                          AuthCookieService authCookieService,
                          SessionService sessionService) {
        this.googleOAuthService = googleOAuthService;
        this.authUserService = authUserService;
        this.authCookieService = authCookieService;
        this.sessionService = sessionService;
    }

    private Map<String, Object> mapUser(DbUserDto user) {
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

        GoogleTokenResponseDto tokenResponse = googleOAuthService.exchangeCodeForTokens(code);
        if (tokenResponse == null || tokenResponse.getAccessToken() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Map<String, Object> googleProfile = googleOAuthService.fetchUserInfo(tokenResponse.getAccessToken());
        if (googleProfile == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        DbUserDto user = authUserService.findOrCreateUser(googleProfile);
        authUserService.saveInitialTokens(user.getId(), tokenResponse);

        String sessionId = UUID.randomUUID().toString();
        sessionService.store(sessionId, user.getId());

        response.addHeader(HttpHeaders.SET_COOKIE, authCookieService.buildSessionCookie(sessionId).toString());

        if (tokenResponse.hasRefreshToken()) {
            response.addHeader(HttpHeaders.SET_COOKIE,
                    authCookieService.buildRefreshTokenCookie(tokenResponse.getRefreshToken()).toString());
        }

        return ResponseEntity.ok(Map.of(
                "user", Map.of(
                        "id", user.getId(),
                        "email", user.getEmail(),
                        "family_name", user.getLastName(),
                        "given_name", user.getFirstName(),
                        "name", user.getFirstName() + " " + user.getLastName()
                ),
                "accessToken", tokenResponse.getAccessToken(),
                "expiresIn", tokenResponse.getExpiresIn()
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

        authUserService.touchLastLogin(userId);

        Optional<DbUserDto> user = authUserService.findById(userId);
        return user
                .map(this::mapUser)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(
            @CookieValue(value = "MT_session", required = false) String sessionId,
            @CookieValue(value = "refreshToken", required = false) String refreshToken) {

        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Integer userId = sessionService.getUserId(sessionId);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        try {
            GoogleTokenResponseDto tokenResponse = googleOAuthService.refreshAccessToken(refreshToken);
            if (tokenResponse == null || tokenResponse.getAccessToken() == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            authUserService.saveRefreshedToken(userId, refreshToken, tokenResponse);

            LOGGER.log(Level.INFO, "Token refreshed for user: " + userId);

            return ResponseEntity.ok(Map.of(
                    "accessToken", tokenResponse.getAccessToken(),
                    "expiresIn", tokenResponse.getExpiresIn()
            ));

        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Token refresh failed for user: " + userId, e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletResponse response,
                                    @CookieValue(value = "MT_session", required = false) String sessionId) {

        if (sessionId != null) {
            sessionService.remove(sessionId);
        }

        response.addHeader(HttpHeaders.SET_COOKIE, authCookieService.buildExpiredSessionCookie().toString());
        response.addHeader(HttpHeaders.SET_COOKIE, authCookieService.buildExpiredRefreshTokenCookie().toString());

        return ResponseEntity.ok().build();
    }
}