package com.shopsphere_userservice.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shopsphere_common_dtos.userservice.UserProfileResponse;
import com.shopsphere_common_dtos.userservice.UserProfileUpdateRequest;
import com.shopsphere_userservice.service.UserProfileService;

@RestController
@RequestMapping("/api/v1/users")
public class UserProfileController {

	private static final Logger logger = LoggerFactory.getLogger(UserProfileController.class);

	private final UserProfileService userProfileService;

	public UserProfileController(UserProfileService userProfileService) {
		this.userProfileService = userProfileService;
	}

	// ============================================================
	// GET USER PROFILE
	// ============================================================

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

	// ============================================================
	// PUT USER PROFILE
	// ============================================================

	@PutMapping("/profile")
	public ResponseEntity<UserProfileResponse> updateUserProfile(@RequestHeader("X-User-Id") Long userId,
			@RequestBody UserProfileUpdateRequest request) {

		logger.info("Received request to update user profile using PUT. userId={}", userId);

		try {

			logger.info("Calling UserProfileService to update profile. userId={}", userId);

			UserProfileResponse response = userProfileService.updateUserProfile(userId, request);

			logger.info("User profile updated successfully using PUT. userId={}", userId);

			logger.debug("Updated user profile response: {}", response);

			return ResponseEntity.ok(response);

		} catch (Exception e) {

			logger.error("Failed to update user profile using PUT. userId={}", userId, e);

			throw e;
		}
	}

	// ============================================================
	// PATCH USER PROFILE
	// ============================================================

	@PatchMapping("/profile")
	public ResponseEntity<UserProfileResponse> patchUserProfile(@RequestHeader("X-User-Id") Long userId,
			@RequestBody UserProfileUpdateRequest request) {

		logger.info("Received request to partially update user profile. userId={}", userId);

		try {

			logger.info("Calling UserProfileService to partially update profile. userId={}", userId);

			UserProfileResponse response = userProfileService.patchUserProfile(userId, request);

			logger.info("User profile partially updated successfully. userId={}", userId);

			logger.debug("Patched user profile response: {}", response);

			return ResponseEntity.ok(response);

		} catch (Exception e) {

			logger.error("Failed to partially update user profile. userId={}", userId, e);

			throw e;
		}
	}
}