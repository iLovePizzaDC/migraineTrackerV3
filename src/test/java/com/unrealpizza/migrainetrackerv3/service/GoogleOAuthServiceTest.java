package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.dto.GoogleTokenResponseDto;
import com.unrealpizza.migrainetrackerv3.exception.GoogleTokenExpiredException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GoogleOAuthServiceTest {

    @Test
    void refreshReturnsTheNewAccessToken() {
        GoogleOAuthService googleOAuthService = service(HttpStatus.OK, """
                {"access_token":"new-access","expires_in":3600}
                """);

        GoogleTokenResponseDto response = googleOAuthService.refreshAccessToken("refresh");

        assertEquals("new-access", response.getAccessToken());
        assertEquals(3600, response.getExpiresIn());
    }

    @Test
    void rejectedRefreshTokenRequiresSignInAgain() {
        GoogleOAuthService googleOAuthService = service(HttpStatus.BAD_REQUEST, """
                {"error":"invalid_grant"}
                """);

        assertThrows(GoogleTokenExpiredException.class, () -> googleOAuthService.refreshAccessToken("refresh"));
    }

    @Test
    void temporaryGoogleFailureIsNotTreatedAsAnExpiredToken() {
        GoogleOAuthService googleOAuthService = service(HttpStatus.BAD_GATEWAY, "unavailable");

        assertThrows(WebClientResponseException.class, () -> googleOAuthService.refreshAccessToken("refresh"));
    }

    private GoogleOAuthService service(HttpStatus status, String body) {
        WebClient webClient = WebClient.builder()
                .exchangeFunction(request -> Mono.just(ClientResponse.create(status)
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .body(body)
                        .build()))
                .build();

        return new GoogleOAuthService("client", "secret", "https://app.example/callback", webClient);
    }
}
