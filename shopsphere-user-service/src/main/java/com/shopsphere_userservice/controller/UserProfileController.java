package com.shopsphere_userservice.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shopsphere_common_dtos.userservice.UserProfileResponse;
import com.shopsphere_userservice.service.UserProfileService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserProfileController {

	private static final Logger logger = LoggerFactory.getLogger(UserProfileController.class);

	private final UserProfileService userProfileService;
	

	public UserProfileController(UserProfileService userProfileService) {
		super();
		this.userProfileService = userProfileService;
	}


	@GetMapping("/profile")
	public ResponseEntity<UserProfileResponse> getUserProfile(@RequestHeader("X-User-Id") Long userId) {

		logger.info("Received request to get user profile. userId={}", userId);

		try {

			logger.info("Calling UserProfileService. userId={}", userId);

			UserProfileResponse response = userProfileService.getUserById(userId);

			logger.info("User profile fetched successfully. userId={}", userId);

			logger.debug("User profile response: {}", response);

			return ResponseEntity.ok(response);

		} catch (Exception e) {

			logger.error("Failed to fetch user profile. userId={}", userId, e);

			throw e;
		}
	}
}
