package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.impl.DbUserVo;
import com.unrealpizza.migrainetrackerv3.service.impl.SessionService;
import com.unrealpizza.migrainetrackerv3.service.impl.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api")
public class UserController {
    private final UserService userService;
    private final SessionService sessionService;

    public static class UserRequest {
        public Integer userId;
    }

    public UserController(UserService userService, SessionService sessionService) {
        this.userService = userService;
        this.sessionService = sessionService;
    }

    @GetMapping("User")
    public Optional<DbUserVo> getUser(@RequestBody UserRequest request) {
        return userService.collectUser(request.userId);
    }

    @PostMapping("User")
    public void postUser(@RequestBody UserRequest request,
                         @RequestParam (required=false) String email,
                         @RequestParam (required=false) String lastName,
                         @RequestParam (required=false) String firstName) {

        userService.updateUser(request.userId , email, lastName, firstName);
    }

    @GetMapping("PremiumUser")
    public boolean getPremiumUser(@CookieValue(value = "MT_session", required = false) String sessionId) {
        if (sessionId == null) {
            return false;
        }

        Integer userId = sessionService.getUserId(sessionId);

        if (userId == null) {
            return false;
        }

        return userService.collectPremiumStatus(userId);
    }

    @PostMapping("PremiumUser")
    public void postPremiumUser(@RequestBody UserRequest request) {
        userService.togglePremium(request.userId);
    }
}
