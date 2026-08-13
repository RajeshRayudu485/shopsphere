package com.shopsphere_auth_service.admin.controllers;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import com.shopsphere_auth_service.service.OtpRedisService;
import com.shopsphere_common_dtos.admin_service.AdminRegisterRequest;
import com.shopsphere_common_dtos.userservice.EmailRequest;
import com.shopsphere_common_dtos.userservice.SendOtpRequest;
import com.shopsphere_common_dtos.userservice.VerifyOtpRequest;
import com.shopsphere_common_dtos.userservice.VerifyOtpResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AdminAuthRegisterController {

	private static final Logger log = LoggerFactory.getLogger(AdminAuthRegisterController.class);

	private final OtpRedisService otpRedisService;
	private final WebClient.Builder webClientBuilder;

	public AdminAuthRegisterController(OtpRedisService otpRedisService, WebClient.Builder webClientBuilder) {

		this.otpRedisService = otpRedisService;
		this.webClientBuilder = webClientBuilder;
	}

	// =========================================================
	// 1. Send OTP for Admin Registration
	// =========================================================

	@PostMapping("/admin/send-otp")
	public ResponseEntity<?> sendOtp(@Valid @RequestBody SendOtpRequest request) {

		try {

			log.info("Admin Auth Service: Received send OTP request. email={}", request.getEmail());

			// 1. Check whether admin email already exists
			log.info("Checking admin email existence. email={}", request.getEmail());

			Boolean emailExists = webClientBuilder.build().get()
					.uri("http://SHOPSPHERE-ADMIN-SERVICE/api/v1/admin/check-email?email={email}", request.getEmail())
					.retrieve().bodyToMono(Boolean.class).block();

			log.info("Admin email check completed. email={}, exists={}", request.getEmail(), emailExists);

			// 2. Stop registration if email already exists
			if (Boolean.TRUE.equals(emailExists)) {

				log.warn("Admin email already registered. email={}", request.getEmail());

				String message = "Admin email " + request.getEmail() + " is already registered";

				return ResponseEntity.status(HttpStatus.CONFLICT).body(message);
			}

			// 3. Generate OTP and save it in Redis
			log.info("Admin email available. Generating OTP. email={}", request.getEmail());

			String otp = otpRedisService.saveGeneratedOtp(request.getEmail());
			System.out
					.println("================================== " + otp + " =======================================");
			log.info("Admin OTP generated and saved successfully. email={}", request.getEmail());

			// 4. Prepare EmailRequest for Notification Service
			EmailRequest emailRequest = new EmailRequest();

			emailRequest.setEmail(request.getEmail());
			emailRequest.setOtp(otp);

			// 5. Call Notification Service
			log.info("Calling Notification Service to send admin OTP. email={}", request.getEmail());

			String notificationResponse = webClientBuilder.build().post()
					.uri("http://SHOPSPHERE-NOTIFICATION-SERVICE/api/v1/notifications/send-otp").bodyValue(emailRequest)
					.retrieve().bodyToMono(String.class).block();

			log.info("Admin OTP sent successfully through Notification Service. email={}, response={}",
					request.getEmail(), notificationResponse);

			// 6. Return success response
			return ResponseEntity.ok("OTP sent successfully to " + request.getEmail());

		} catch (WebClientResponseException ex) {

			log.error("Admin service/Notification service call failed. status={}, response={}", ex.getStatusCode(),
					ex.getResponseBodyAsString());

			return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.APPLICATION_JSON)
					.body(ex.getResponseBodyAsString());

		} catch (Exception ex) {

			log.error("Unexpected error while sending admin OTP. email={}", request.getEmail(), ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to send admin OTP");
		}
	}
	// =========================================================
	// 2. Verify OTP
	// =========================================================

	@PostMapping("/admin/verify-otp")
	public ResponseEntity<?> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {

		try {

			log.info("Admin OTP verification request received. email={}", request.getEmail());

			VerifyOtpResponse response = otpRedisService.verifyOtp(request);

			log.info("Admin OTP verification successful. email={}", request.getEmail());

			return ResponseEntity.ok(response);

		} catch (ResponseStatusException ex) {

			log.warn("Admin OTP verification failed. email={}, reason={}", request.getEmail(), ex.getReason());

			return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.APPLICATION_JSON)
					.body(Map.of("status", ex.getStatusCode().value(),

							"error", ((HttpStatus) ex.getStatusCode()).getReasonPhrase(),

							"message", ex.getReason()));

		} catch (Exception ex) {

			log.error("Unexpected error during admin OTP verification. email={}", request.getEmail(), ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("status", 500,

					"error", "Internal Server Error",

					"message", "Something went wrong"));
		}
	}

	// =========================================================
	// 3. Register Admin
	// =========================================================

	@PostMapping("/admin/register")
	public ResponseEntity<?> registerAdmin(
	        @Valid @RequestBody AdminRegisterRequest request) {

	    try {

	        log.info(
	            "AUTH received admin registration. email={}, tokenPresent={}",
	            request.getEmail(),
	            request.getVerificationToken() != null
	                && !request.getVerificationToken().isBlank()
	        );

	        boolean isTokenValid =
	                otpRedisService.verifyRegistrationTokenForAdmin(request);

	        if (!isTokenValid) {

	            log.warn(
	                "Admin registration blocked. Invalid or expired verification token. email={}",
	                request.getEmail()
	            );

	            return ResponseEntity.status(HttpStatus.FORBIDDEN)
	                    .body("Email verification required before admin registration");
	        }

	        // rest of your existing code...
			log.info("Admin registration token verified successfully. email={}", request.getEmail());

			// =====================================================
			// 2. Check whether phone number already exists
			// =====================================================

			Boolean phoneExists = webClientBuilder.build().get()
					.uri("http://SHOPSPHERE-ADMIN-SERVICE/api/v1/admin/check-phone?phone={phone}", request.getPhone())
					.retrieve().bodyToMono(Boolean.class).block();

			if (Boolean.TRUE.equals(phoneExists)) {

				log.warn("Admin registration failed. Phone already registered. phone={}", request.getPhone());

				return ResponseEntity.status(HttpStatus.CONFLICT).body("Phone number already registered");
			}

			// =====================================================
			// 3. Create Admin
			// =====================================================

			log.info("Calling Admin Service to create admin. email={}", request.getEmail());

			String response = webClientBuilder.build().post()
					.uri("http://SHOPSPHERE-ADMIN-SERVICE/api/v1/admin/register").bodyValue(request).retrieve()
					.bodyToMono(String.class).block();

			// =====================================================
			// 4. Delete verification token ONLY after successful
			// Admin Service registration
			// =====================================================

			otpRedisService.deleteRegistrationToken(request.getEmail());

			log.info("Admin registration completed successfully. Verification token deleted. email={}",
					request.getEmail());

			return ResponseEntity.status(HttpStatus.CREATED).body(response);

		} catch (WebClientResponseException ex) {

			log.error("Admin Service registration failed. status={}, response={}", ex.getStatusCode(),
					ex.getResponseBodyAsString());

			// IMPORTANT:
			// Do NOT delete the verification token here.
			// The user should be able to fix the data and try again.

			return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.APPLICATION_JSON)
					.body(ex.getResponseBodyAsString());

		} catch (Exception ex) {

			log.error("Unexpected error during admin registration. email={}", request.getEmail(), ex);

			// IMPORTANT:
			// Do NOT delete the verification token here.

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Admin registration failed due to an internal server error");
		}
	}
}
