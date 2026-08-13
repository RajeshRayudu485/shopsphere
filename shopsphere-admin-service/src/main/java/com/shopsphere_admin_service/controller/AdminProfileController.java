package com.shopsphere_admin_service.controller;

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

import com.shopsphere_admin_service.service.AdminProfileService;
import com.shopsphere_common_dtos.admin_service.AdminProfileResponse;
import com.shopsphere_common_dtos.admin_service.AdminProfileUpdateRequest;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminProfileController {

	private static final Logger logger =
			LoggerFactory.getLogger(AdminProfileController.class);

	private final AdminProfileService adminProfileService;

	public AdminProfileController(AdminProfileService adminProfileService) {
		this.adminProfileService = adminProfileService;
	}

	// ============================================================
	// GET ADMIN PROFILE
	// ============================================================

	@GetMapping("/profile")
	public ResponseEntity<AdminProfileResponse> getAdminProfile(
			@RequestHeader("X-User-Id") Long userId) {

		logger.info("Received request to get admin profile. userId={}", userId);

		try {

			logger.info("Calling AdminProfileService. userId={}", userId);

			AdminProfileResponse response =
					adminProfileService.getAdminById(userId);

			logger.info(
					"Admin profile fetched successfully. userId={}",
					userId);

			logger.debug(
					"Admin profile response: {}",
					response);

			return ResponseEntity.ok(response);

		} catch (Exception e) {

			logger.error(
					"Failed to fetch admin profile. userId={}",
					userId,
					e);

			throw e;
		}
	}

	// ============================================================
	// PUT ADMIN PROFILE
	// ============================================================

	@PutMapping("/profile")
	public ResponseEntity<AdminProfileResponse> updateAdminProfile(
			@RequestHeader("X-User-Id") Long userId,
			@RequestBody AdminProfileUpdateRequest request) {

		logger.info(
				"Received request to update admin profile using PUT. userId={}",
				userId);

		try {

			logger.info(
					"Calling AdminProfileService to update profile. userId={}",
					userId);

			AdminProfileResponse response =
					adminProfileService.updateAdminProfile(
							userId,
							request);

			logger.info(
					"Admin profile updated successfully using PUT. userId={}",
					userId);

			logger.debug(
					"Updated admin profile response: {}",
					response);

			return ResponseEntity.ok(response);

		} catch (Exception e) {

			logger.error(
					"Failed to update admin profile using PUT. userId={}",
					userId,
					e);

			throw e;
		}
	}

	// ============================================================
	// PATCH ADMIN PROFILE
	// ============================================================

	@PatchMapping("/profile")
	public ResponseEntity<AdminProfileResponse> patchAdminProfile(
			@RequestHeader("X-User-Id") Long userId,
			@RequestBody AdminProfileUpdateRequest request) {

		logger.info(
				"Received request to partially update admin profile. userId={}",
				userId);

		try {

			logger.info(
					"Calling AdminProfileService to partially update profile. userId={}",
					userId);

			AdminProfileResponse response =
					adminProfileService.patchAdminProfile(
							userId,
							request);

			logger.info(
					"Admin profile partially updated successfully. userId={}",
					userId);

			logger.debug(
					"Patched admin profile response: {}",
					response);

			return ResponseEntity.ok(response);

		} catch (Exception e) {

			logger.error(
					"Failed to partially update admin profile. userId={}",
					userId,
					e);

			throw e;
		}
	}
}