package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.dto.DbUserDto;
import com.unrealpizza.migrainetrackerv3.dto.GoogleTokenResponseDto;
import com.unrealpizza.migrainetrackerv3.service.AuthCookieService;
import com.unrealpizza.migrainetrackerv3.service.AuthUserService;
import com.unrealpizza.migrainetrackerv3.service.GoogleOAuthService;
import com.unrealpizza.migrainetrackerv3.service.GoogleTokenService;
import com.unrealpizza.migrainetrackerv3.service.SessionService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final GoogleOAuthService googleOAuthService;
    private final GoogleTokenService googleTokenService;
    private final AuthUserService authUserService;
    private final AuthCookieService authCookieService;
    private final SessionService sessionService;

    public AuthController(GoogleOAuthService googleOAuthService,
                          GoogleTokenService googleTokenService,
                          AuthUserService authUserService,
                          AuthCookieService authCookieService,
                          SessionService sessionService) {
        this.googleOAuthService = googleOAuthService;
        this.googleTokenService = googleTokenService;
        this.authUserService = authUserService;
        this.authCookieService = authCookieService;
        this.sessionService = sessionService;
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
        googleTokenService.store(user.id(), tokenResponse);

        String sessionId = UUID.randomUUID().toString();
        sessionService.store(sessionId, user.id());
        authCookieService.writeSessionCookie(response, sessionId);

        if (tokenResponse.hasRefreshToken()) {
            authCookieService.writeRefreshTokenCookie(response, tokenResponse.getRefreshToken());
        }

        Map<String, Object> responseBody = new LinkedHashMap<>(userResponse(user));
        responseBody.put("accessToken", tokenResponse.getAccessToken());
        responseBody.put("expiresIn", tokenResponse.getExpiresIn());
        return ResponseEntity.ok(responseBody);
    }

    @GetMapping("/me")
    public ResponseEntity<?> me(
            @CookieValue(value = AuthCookieService.SESSION_COOKIE, required = false) String sessionId) {

        Integer userId = userIdFromSession(sessionId);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        authUserService.touchLastLogin(userId);

        return authUserService.findById(userId)
                .map(user -> ResponseEntity.ok(userResponse(user)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(
            @CookieValue(value = AuthCookieService.SESSION_COOKIE, required = false) String sessionId,
            @CookieValue(value = AuthCookieService.REFRESH_COOKIE, required = false) String refreshToken) {

        Integer userId = userIdFromSession(sessionId);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        GoogleTokenResponseDto tokenResponse = googleTokenService.refresh(userId, refreshToken);
        return ResponseEntity.ok(Map.of(
                "accessToken", tokenResponse.getAccessToken(),
                "expiresIn", tokenResponse.getExpiresIn()
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            HttpServletResponse response,
            @CookieValue(value = AuthCookieService.SESSION_COOKIE, required = false) String sessionId) {

        if (sessionId != null) {
            sessionService.remove(sessionId);
        }

        authCookieService.writeExpiredCookies(response);
        return ResponseEntity.ok().build();
    }

    private Integer userIdFromSession(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            return null;
        }

        return sessionService.getUserId(sessionId);
    }

    private Map<String, Object> userResponse(DbUserDto user) {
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
}
