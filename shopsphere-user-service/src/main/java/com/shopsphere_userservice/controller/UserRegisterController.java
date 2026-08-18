package com.shopsphere_userservice.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shopsphere_common_dtos.userservice.UpdatePasswordRequest;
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

<<<<<<< HEAD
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

	@PatchMapping("/update-password")
	public ResponseEntity<?> updatePassword(@Valid @RequestBody UpdatePasswordRequest request) {

		try {

			log.info("========================================");
			log.info("UPDATE PASSWORD REQUEST RECEIVED");
			log.info("Email={}", request.getEmail());

			registartionService.updatePassword(request.getEmail(), request.getNewPassword());

			log.info("Password updated successfully. email={}", request.getEmail());

			return ResponseEntity.ok("Password updated successfully");

		} catch (RuntimeException ex) {

			log.error("Password update failed. email={}", request.getEmail(), ex);

			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());

		} catch (Exception ex) {

			log.error("Unexpected error while updating password", ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Unable to update password");
		}
	}
=======
    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody UserRegisterRequest request) {
        log.info("User Service API: Processing registration for email {}", request.getEmail());
        String response = registrationService.registerUser(request);
        return ResponseEntity.ok(response);
    }
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc
}