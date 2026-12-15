package com.unrealpizza.migrainetrackerv3.interceptor;

import com.unrealpizza.migrainetrackerv3.service.AuthCookieService;
import com.unrealpizza.migrainetrackerv3.service.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class SessionAuthInterceptor implements HandlerInterceptor {

    public static final String USER_ID_ATTRIBUTE = "userId";

    private final SessionService sessionService;

    public SessionAuthInterceptor(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) {
        if (HttpMethod.OPTIONS.matches(request.getMethod())) {

            return true;
        }

        String sessionId = AuthCookieService.read(request, AuthCookieService.SESSION_COOKIE);

        if (sessionId == null) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());

            return false;
        }

        Integer userId = sessionService.getUserId(sessionId);
        if (userId == null) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());

            return false;
        }

        request.setAttribute(USER_ID_ATTRIBUTE, userId);

        return true;
    }
}