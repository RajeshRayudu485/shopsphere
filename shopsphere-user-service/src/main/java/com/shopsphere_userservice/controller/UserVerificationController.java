package com.shopsphere_userservice.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.shopsphere_common_dtos.userservice.UserResponse;
import com.shopsphere_userservice.service.UserVerficationService;

@RestController
@RequestMapping("/api/v1/users")
public class UserVerificationController {

    private static final Logger log =
            LoggerFactory.getLogger(UserVerificationController.class);

    private final UserVerficationService userVerificationService;

    public UserVerificationController(
            UserVerficationService userVerificationService) {
        this.userVerificationService = userVerificationService;
    }

    @GetMapping("/check-email")
    public ResponseEntity<Boolean> checkEmail(
            @RequestParam String email) {

        log.info("Checking email existence for {}", email);

        boolean exists = userVerificationService.checkEmail(email);

        log.info("Email exists: {}", exists);

        return ResponseEntity.ok(exists);
    }

    @GetMapping("/check-mobile")
    public ResponseEntity<Boolean> checkMobile(
            @RequestParam String phoneNumber) {

        log.info("Checking mobile existence for {}", phoneNumber);

        boolean exists =
                userVerificationService.existsByPhoneNumber(phoneNumber);

        log.info("Mobile exists: {}", exists);

        return ResponseEntity.ok(exists);
    }

    @GetMapping("/exists/{userId}")
    public ResponseEntity<UserResponse> userExists(
            @PathVariable Long userId) {

        log.info("Checking user. userId={}", userId);

        UserResponse userResponse =
                userVerificationService.getUserById(userId);

        if (userResponse == null) {
            log.warn("User not found. userId={}", userId);
            return ResponseEntity.notFound().build();
        }

        log.info("User found successfully. userId={}", userId);

        return ResponseEntity.ok(userResponse);
    }
}