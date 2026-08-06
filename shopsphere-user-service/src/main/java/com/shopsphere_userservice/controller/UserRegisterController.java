package com.shopsphere_userservice.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shopsphere_common_dtos.userservice.UserRegisterRequest;
import com.shopsphere_userservice.service.UserRegistartionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/users")
public class UserRegisterController {

    private static final Logger log = LoggerFactory.getLogger(UserRegisterController.class);

    private final UserRegistartionService registrationService;

    public UserRegisterController(UserRegistartionService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody UserRegisterRequest request) {
        log.info("User Service API: Processing registration for email {}", request.getEmail());
        String response = registrationService.registerUser(request);
        return ResponseEntity.ok(response);
    }
}