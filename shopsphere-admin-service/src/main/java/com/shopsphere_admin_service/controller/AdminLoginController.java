package com.shopsphere_admin_service.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shopsphere_admin_service.exception.InvalidCredentialsException;
import com.shopsphere_admin_service.service.AdminLoginService;
import com.shopsphere_common_dtos.admin_service.AdminLoginRequest;
import com.shopsphere_common_dtos.admin_service.AdminLoginResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminLoginController {

	private static final Logger log = LoggerFactory.getLogger(AdminLoginController.class);

	private final AdminLoginService adminLoginService;

	public AdminLoginController(AdminLoginService adminLoginService) {

		this.adminLoginService = adminLoginService;
	}

	// ============================================================
	// ADMIN LOGIN
	// ============================================================

	@PostMapping("/login")
	public ResponseEntity<?> loginAdmin(@Valid @RequestBody AdminLoginRequest request) {

		log.info("Admin login request received. email={}", request.getEmail());

		try {

			AdminLoginResponse response = adminLoginService.loginAdmin(request);

			log.info("Admin login successful. email={}", request.getEmail());

			return ResponseEntity.ok(response);

		} catch (InvalidCredentialsException ex) {

			log.warn("Admin login failed. email={}, reason={}", request.getEmail(), ex.getMessage());

			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ex.getMessage());

		} catch (Exception ex) {

			log.error("Unexpected error during admin login. email={}", request.getEmail(), ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Admin login failed");
		}
	}
}