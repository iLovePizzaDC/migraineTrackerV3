package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.dto.DbUserDto;
import com.unrealpizza.migrainetrackerv3.dto.GoogleTokenResponseDto;
import com.unrealpizza.migrainetrackerv3.exception.GoogleTokenExpiredException;
import com.unrealpizza.migrainetrackerv3.service.AuthCookieService;
import com.unrealpizza.migrainetrackerv3.service.AuthUserService;
import com.unrealpizza.migrainetrackerv3.service.GoogleOAuthService;
import com.unrealpizza.migrainetrackerv3.service.SessionService;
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
                        "id", user.id(),
                        "email", user.email(),
                        "family_name", user.lastName(),
                        "given_name", user.firstName(),
                        "name", user.firstName() + " " + user.lastName()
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
        authUserService.saveInitialTokens(user.id(), tokenResponse);

        String sessionId = UUID.randomUUID().toString();
        sessionService.store(sessionId, user.id());

        response.addHeader(HttpHeaders.SET_COOKIE, authCookieService.buildSessionCookie(sessionId).toString());

        if (tokenResponse.hasRefreshToken()) {
            response.addHeader(HttpHeaders.SET_COOKIE,
                    authCookieService.buildRefreshTokenCookie(tokenResponse.getRefreshToken()).toString());
        }

        return ResponseEntity.ok(Map.of(
                "user", Map.of(
                        "id", user.id(),
                        "email", user.email(),
                        "family_name", user.lastName(),
                        "given_name", user.firstName(),
                        "name", user.firstName() + " " + user.lastName()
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
            return unauthorizedGoogleToken();
        }

        try {
            GoogleTokenResponseDto tokenResponse = googleOAuthService.refreshAccessToken(refreshToken);
            if (tokenResponse == null || tokenResponse.getAccessToken() == null) {
                return unauthorizedGoogleToken();
            }

            authUserService.saveRefreshedToken(userId, refreshToken, tokenResponse);

            LOGGER.log(Level.INFO, "Token refreshed for user: " + userId);

            return ResponseEntity.ok(Map.of(
                    "accessToken", tokenResponse.getAccessToken(),
                    "expiresIn", tokenResponse.getExpiresIn()
            ));

        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Token refresh failed for user: " + userId, e);

            return unauthorizedGoogleToken();
        }
    }

    private ResponseEntity<Map<String, String>> unauthorizedGoogleToken() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", GoogleTokenExpiredException.ERROR_CODE));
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