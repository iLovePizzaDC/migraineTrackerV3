package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.impl.DbUserVo;
import com.unrealpizza.migrainetrackerv3.service.impl.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api")
public class UserController {
    private final UserService userService;

    public static class UserRequest {
        public String googleUserId;
    }

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("User")
    public Optional<DbUserVo> getUser(@RequestBody UserRequest request) {
        return userService.collectUser(request.googleUserId);
    }

    @PostMapping("User")
    public void postUser(@RequestBody UserRequest request,
                         @RequestParam (required=false) String email,
                         @RequestParam (required=false) String lastName,
                         @RequestParam (required=false) String firstName) {
        userService.updateUser(request.googleUserId, email, lastName, firstName);
    }

    @GetMapping("PremiumUser")
    public boolean getPremiumUser(@RequestParam String googleUserId) {
        return userService.collectPremiumStatus(googleUserId);
    }

    @PostMapping("PremiumUser")
    public void postPremiumUser(@RequestBody UserRequest request) {
        userService.togglePremium(request.googleUserId);
    }
}
