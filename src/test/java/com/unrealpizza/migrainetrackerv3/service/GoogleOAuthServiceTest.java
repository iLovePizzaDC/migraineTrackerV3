package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.dto.GoogleTokenResponseDto;
import com.unrealpizza.migrainetrackerv3.exception.GoogleTokenExpiredException;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
    void codeExchangeReadsTheFullGoogleTokenPayload() {
        GoogleOAuthService googleOAuthService = service(HttpStatus.OK, """
                {
                  "access_token":"ya29.access",
                  "expires_in":3599,
                  "refresh_token":"1//refresh",
                  "scope":"openid email",
                  "token_type":"Bearer",
                  "id_token":"header.payload.sig"
                }
                """);

        GoogleTokenResponseDto response = googleOAuthService.exchangeCodeForTokens("auth-code");

        assertEquals("ya29.access", response.getAccessToken());
        assertEquals("1//refresh", response.getRefreshToken());
        assertEquals(3599, response.getExpiresIn());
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

    @Test
    void formPostSendsTheAuthorizationCode() throws IOException {
        AtomicReference<String> seenBody = new AtomicReference<>();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/token", exchange -> {
            seenBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] response = "{\"access_token\":\"a\",\"expires_in\":3600,\"refresh_token\":\"r\"}".getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json;charset=UTF-8");
            exchange.sendResponseHeaders(200, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });
        server.start();

        try {
            MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
            params.add("client_id", "client");
            params.add("client_secret", "secret");
            params.add("code", "abc/def+ghi=");
            params.add("redirect_uri", "http://localhost:5173/home/");
            params.add("grant_type", "authorization_code");

            int port = server.getAddress().getPort();
            GoogleTokenResponseDto response = WebClient.create()
                    .post()
                    .uri("http://127.0.0.1:" + port + "/token")
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(BodyInserters.fromFormData(params))
                    .retrieve()
                    .bodyToMono(GoogleTokenResponseDto.class)
                    .block();

            assertNotNull(response);
            assertEquals("a", response.getAccessToken());
            assertEquals(
                    "client_id=client&client_secret=secret&code=abc%2Fdef%2Bghi%3D&redirect_uri=http%3A%2F%2Flocalhost%3A5173%2Fhome%2F&grant_type=authorization_code",
                    seenBody.get()
            );
        } finally {
            server.stop(0);
        }
    }

    @Test
    void userInfoIdStaysAString() {
        GoogleOAuthService googleOAuthService = service(HttpStatus.OK, """
                {
                  "id": "104567890123456789012",
                  "email": "nico@example.com",
                  "verified_email": true,
                  "name": "Nico Betz",
                  "given_name": "Nico",
                  "family_name": "Betz",
                  "picture": "https://lh3.googleusercontent.com/a/photo",
                  "locale": "de"
                }
                """);

        var profile = googleOAuthService.fetchUserInfo("token");

        assertInstanceOf(String.class, profile.get("id"));
        assertEquals("104567890123456789012", profile.get("id"));
        assertEquals("Nico", profile.get("given_name"));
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
