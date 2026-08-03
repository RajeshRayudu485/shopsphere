package com.shopsphere_userservice.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.shopsphere_common_dtos.userservice.UserRegisterRequest;
import com.shopsphere_userservice.service.UserRegistartionService;

@RestController
@RequestMapping("/api/v1/users")
public class UserRegisterController {

	private static final Logger log = LoggerFactory.getLogger(UserRegisterController.class);

	private final UserRegistartionService registartionService;

	public UserRegisterController(UserRegistartionService registartionService) {

		this.registartionService = registartionService;
	}

	@PostMapping("/register")
	public ResponseEntity<?> register(@RequestBody UserRegisterRequest request) {

		log.info("User registration request received for email: {}", request.getEmail());

		try {

			String response = registartionService.registerUser(request);

			log.info("User registration completed for email: {}", request.getEmail());

			return ResponseEntity.ok(response);

		} catch (Exception e) {

			log.error("User registration failed for email: {}", request.getEmail(), e);

			return ResponseEntity.internalServerError().body("Registration failed");
		}
	}
}