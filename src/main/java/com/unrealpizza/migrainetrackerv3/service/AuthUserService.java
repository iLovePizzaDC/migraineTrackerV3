package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.dto.DbUserDto;
import com.unrealpizza.migrainetrackerv3.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class AuthUserService {

    private final UserRepository userRepository;

    public AuthUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public DbUserDto findOrCreateUser(Map<String, Object> googleProfile) {
        String googleUserId = (String) googleProfile.get("id");
        Optional<Integer> existingUserId = userRepository.getUserIdByGoogleUserId(googleUserId);

        DbUserDto user;
        if (existingUserId.isPresent()) {
            user = userRepository.getUser(existingUserId.get()).orElseThrow();
        } else {
            String email = (String) googleProfile.get("email");
            String firstName = (String) googleProfile.get("given_name");
            String lastName = (String) googleProfile.get("family_name");

            int newUserId = userRepository.insertNewUser(googleUserId, email, lastName, firstName);
            user = userRepository.getUser(newUserId).orElseThrow();
        }

        userRepository.updateUserLastLoginDate(user.id());
        return user;
    }

    public Optional<DbUserDto> findById(int userId) {
        return userRepository.getUser(userId);
    }

    public void touchLastLogin(int userId) {
        userRepository.updateUserLastLoginDate(userId);
    }
}