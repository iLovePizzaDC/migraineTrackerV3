package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.impl.DbUserVo;
import com.unrealpizza.migrainetrackerv3.service.impl.UserService;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = {"http://localhost:8080", "http://localhost:3000", "https://migrainetracker.ddns.net"})
public class UserController {

    @GetMapping("User")
    public DbUserVo getUser(@RequestBody String googleUserId) {

        UserService userService = new UserService(googleUserId);

        return userService.collectUser();
    }

    @PostMapping("User")
    public void postUser(@RequestBody String googleUserId,
                         @RequestParam (required=false) String email,
                         @RequestParam (required=false) String lastName,
                         @RequestParam (required=false) String firstName) {

        UserService userService = new UserService(googleUserId, email, lastName, firstName);
        userService.updateUser();
    }

    @GetMapping("PremiumUser")
    public boolean getPremiumUser(@RequestParam String googleUserId) {

        UserService userService = new UserService(googleUserId);

        return userService.collectPremiumStatus();
    }

    @PostMapping("PremiumUser")
    public void postPremiumUser(@RequestBody String googleUserId) {

        UserService userService = new UserService(googleUserId);
        userService.togglePremium();
    }
}
