package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.exception.EventNotStoredException;
import com.unrealpizza.migrainetrackerv3.exception.GoogleTokenExpiredException;
import com.unrealpizza.migrainetrackerv3.exception.InvalidRequestException;
import com.unrealpizza.migrainetrackerv3.service.AuthCookieService;
import com.unrealpizza.migrainetrackerv3.service.SessionService;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ApiExceptionHandlerTest {

    @Test
    void expiredGoogleTokenEndsTheSessionAndTellsTheClientToSignIn() {
        SessionService sessionService = mock(SessionService.class);
        ApiExceptionHandler handler = new ApiExceptionHandler(sessionService, new AuthCookieService());

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setCookies(new Cookie("MT_session", "session-1"));

        var response = handler.handleGoogleTokenExpired(
                new GoogleTokenExpiredException("Google refused to refresh the access token"),
                request
        );

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals(Map.of("error", GoogleTokenExpiredException.ERROR_CODE), response.getBody());
        verify(sessionService).remove("session-1");

        List<String> cookies = response.getHeaders().getOrEmpty(HttpHeaders.SET_COOKIE);
        assertEquals(2, cookies.size());
        assertTrue(cookies.stream().anyMatch(cookie -> cookie.startsWith("MT_session=")));
        assertTrue(cookies.stream().anyMatch(cookie -> cookie.startsWith("refreshToken=")));
    }

    @Test
    void invalidRequestBecomesABadRequestWithTheMessage() {
        ApiExceptionHandler handler = new ApiExceptionHandler(mock(SessionService.class), new AuthCookieService());

        var response = handler.handleInvalidRequest(new InvalidRequestException("Quantity must be 0 or greater"));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Quantity must be 0 or greater", response.getBody());
    }

    @Test
    void eventNotStoredBecomesAnInternalServerError() {
        ApiExceptionHandler handler = new ApiExceptionHandler(mock(SessionService.class), new AuthCookieService());

        var response = handler.handleEventNotStored(new EventNotStoredException());

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Migraine event was not created", response.getBody());
    }
}
