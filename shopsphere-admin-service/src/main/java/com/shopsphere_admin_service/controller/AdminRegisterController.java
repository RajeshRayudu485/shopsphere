package com.shopsphere_admin_service.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.shopsphere_admin_service.service.AdminRegisterService;
import com.shopsphere_common_dtos.admin_service.AdminRegisterRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminRegisterController {

	private static final Logger log = LoggerFactory.getLogger(AdminRegisterController.class);

	private final AdminRegisterService adminRegisterService;

	public AdminRegisterController(AdminRegisterService adminRegisterService) {

		this.adminRegisterService = adminRegisterService;
	}

	// Check whether admin email already exists
	@GetMapping("/check-email")
	public ResponseEntity<Boolean> checkEmail(@RequestParam String email) {

		log.info("Received admin email existence check request. email={}", email);

		boolean exists = adminRegisterService.existsByEmail(email);

		log.info("Admin email existence check completed. email={}, exists={}", email, exists);

		return ResponseEntity.ok(exists);
	}
	@GetMapping("/check-phone")
	public ResponseEntity<Boolean> checkPhone(
	        @RequestParam String phone) {

	    boolean exists = adminRegisterService.existsByPhone(phone);

	    log.info(
	        "Admin phone existence check completed. phone={}, exists={}",
	        phone,
	        exists
	    );

	    return ResponseEntity.ok(exists);
	}

	// 2. Register Admin
	@PostMapping("/register")
	public ResponseEntity<?> registerAdmin(@Valid @RequestBody AdminRegisterRequest request) {
		 System.out.println("========== ADMIN REGISTER CONTROLLER REACHED ==========");

		try {

			log.info("Admin registration request received. email={}, phone={}", request.getEmail(), request.getPhone());

			String response = adminRegisterService.registerAdmin(request);

			log.info("Admin registration completed successfully. email={}", request.getEmail());

			return ResponseEntity.status(HttpStatus.CREATED).body(response);

		} catch (Exception ex) {

			log.error("Admin registration failed. email={}", request.getEmail(), ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Admin registration failed");
		}
	}

}