package com.shopsphere_userservice.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shopsphere_common_dtos.userservice.UserResponse;
import com.shopsphere_userservice.service.UserVerfication;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@RequiredArgsConstructor
@Slf4j
@RestController
@RequestMapping("/api/v1/users")
public class UserVerificationController {
	
	private static final Logger logger = LoggerFactory.getLogger(UserVerificationController.class);

	 private final UserVerfication userVerificationService;
	 

		public UserVerificationController(UserVerfication userVerificationService) {
		super();
		this.userVerificationService = userVerificationService;
	}


		@GetMapping("/check-email")
	    public ResponseEntity<Boolean> checkEmail(
	            @RequestParam String email) {

	        System.out.println("CHECK EMAIL API HIT");

	        boolean exists = userVerificationService.checkEmail(email);

	        System.out.println("RETURNING : " + exists);

	        return ResponseEntity.ok(exists);
	    }
		@GetMapping("/check-mobile")
		public ResponseEntity<Boolean> checkMobile(
		        @RequestParam String phoneNumber) {

		    return ResponseEntity.ok(
		    		userVerificationService.existsByPhoneNumber(phoneNumber)
		    );
		}
		@GetMapping("/exists/{userId}")
		public ResponseEntity<UserResponse> userExists(@PathVariable Long userId) {

		    logger.info("Checking user. userId={}", userId);

		    UserResponse userResponse = userVerificationService.getUserById(userId);

		    if (userResponse == null) {

		        logger.warn("User not found. userId={}", userId);

		        return ResponseEntity.notFound().build();
		    }

		    logger.info("User found successfully. userId={}", userId);

		    return ResponseEntity.ok(userResponse);
		}

}
