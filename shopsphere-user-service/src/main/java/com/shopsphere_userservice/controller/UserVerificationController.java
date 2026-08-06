package com.shopsphere_userservice.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.shopsphere_userservice.service.UserVerficationService;


@RestController
@RequestMapping("/api/v1/users")
public class UserVerificationController {

    private static final Logger log = LoggerFactory.getLogger(UserVerificationController.class);

    private final UserVerficationService userVerificationService;

    public UserVerificationController(UserVerficationService userVerificationService) {
        this.userVerificationService = userVerificationService;
    }

    @GetMapping("/check-email")
    public ResponseEntity<Boolean> checkEmail(@RequestParam String email) {
        log.info("User Service API: Checking email existence for {}", email);
        boolean exists = userVerificationService.checkEmail(email);
        return ResponseEntity.ok(exists);
    }
}