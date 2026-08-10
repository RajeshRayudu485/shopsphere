package com.shopsphere_auth_service.controller;

import java.util.UUID;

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

import com.shopsphere_auth_service.service.OtpRedisService;
import com.shopsphere_common_dtos.userservice.ForgotPasswordRequest;
import com.shopsphere_common_dtos.userservice.PasswordResetEmailRequest;
import com.shopsphere_common_dtos.userservice.ResetPasswordRequest;
import com.shopsphere_common_dtos.userservice.UpdatePasswordRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthPasswordController {

	private static final Logger log = LoggerFactory.getLogger(AuthPasswordController.class);

	private final WebClient.Builder webClientBuilder;

	private final OtpRedisService otpRedisService;

	public AuthPasswordController(WebClient.Builder webClientBuilder, OtpRedisService otpRedisService) {

		this.webClientBuilder = webClientBuilder;
		this.otpRedisService = otpRedisService;
	}

	// ============================================================
	// FORGOT PASSWORD
	// ============================================================

	@PostMapping("/forgot-password")
	public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {

		try {

			log.info("========================================");
			log.info("FORGOT PASSWORD REQUEST RECEIVED");

			log.info("Email={}", request.getEmail());

			// ====================================================
			// 1. Check whether user exists
			// ====================================================

			log.info("Checking email in User Service. email={}", request.getEmail());

			Boolean emailExists = webClientBuilder.build().get()
					.uri("http://SHOPSPHERE-USER-SERVICE" + "/api/v1/users/check-email" + "?email={email}",
							request.getEmail())
					.retrieve().bodyToMono(Boolean.class).block();

			log.info("User Service email check completed. exists={}", emailExists);

			// ====================================================
			// 2. User does not exist
			// ====================================================

			if (!Boolean.TRUE.equals(emailExists)) {

				log.info("Forgot password requested for non-existing email");

				return ResponseEntity
						.ok("If an account exists with this email, " + "a password reset link has been sent");
			}

			// ====================================================
			// 3. Generate reset token
			// ====================================================

			String resetToken = UUID.randomUUID().toString();
			
			System.out.println("================================== " +resetToken+" ==================================");

			log.info("Password reset token generated");

			// ====================================================
			// 4. Save reset token in Redis
			// ====================================================

			otpRedisService.savePasswordResetToken(request.getEmail(), resetToken);

			log.info("Password reset token saved in Redis");

			// ====================================================
			// 5. Send email through Notification Service
			// ====================================================

			log.info("Calling Notification Service to send reset email");

			PasswordResetEmailRequest emailRequest = new PasswordResetEmailRequest();

			emailRequest.setEmail(request.getEmail());

			emailRequest.setToken(resetToken);

			webClientBuilder.build().post()
					.uri("http://SHOPSPHERE-NOTIFICATION-SERVICE" + "/api/v1/notifications/password-reset")
					.bodyValue(emailRequest).retrieve().bodyToMono(String.class).block();

			log.info("Password reset email sent successfully. email={}", request.getEmail());

			return ResponseEntity.ok("If an account exists with this email, " + "a password reset link has been sent");

		} catch (WebClientResponseException ex) {

			log.error("Service communication failed. status={}, response={}", ex.getStatusCode(),
					ex.getResponseBodyAsString());

			return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.APPLICATION_JSON)
					.body(ex.getResponseBodyAsString());

		} catch (Exception ex) {

			log.error("Unexpected error during forgot password. email={}", request.getEmail(), ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Unable to process forgot password request");
		}
	}

	// ============================================================
	// RESET PASSWORD
	// ============================================================

	@PostMapping("/reset-password")
	public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {

		try {

			log.info("========================================");
			log.info("RESET PASSWORD REQUEST RECEIVED");

			// ====================================================
			// 1. Validate reset token and get email
			// ====================================================

			String email = otpRedisService.getEmailByPasswordResetToken(request.getToken());

			if (email == null || email.isBlank()) {

				log.warn("Invalid or expired reset token");

				return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid or expired password reset token");
			}

			log.info("Reset token is valid. Calling User Service. email={}", email);

			// ====================================================
			// 2. Create update password request
			// ====================================================

			UpdatePasswordRequest updatePasswordRequest = new UpdatePasswordRequest();

			updatePasswordRequest.setEmail(email);

			updatePasswordRequest.setNewPassword(request.getNewPassword());

			// ====================================================
			// 3. Call User Service
			// ====================================================

			String response = webClientBuilder.build().patch()
					.uri("http://SHOPSPHERE-USER-SERVICE" + "/api/v1/users/update-password")
					.bodyValue(updatePasswordRequest).retrieve().bodyToMono(String.class).block();

			// ====================================================
			// 4. Delete token AFTER successful password update
			// ====================================================

			otpRedisService.deletePasswordResetToken(request.getToken());

			log.info("Password updated successfully. email={}", email);

			return ResponseEntity.ok(response);

		} catch (WebClientResponseException ex) {

			log.error("User Service password update failed. status={}, response={}", ex.getStatusCode(),
					ex.getResponseBodyAsString());

			return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.APPLICATION_JSON)
					.body(ex.getResponseBodyAsString());

		} catch (Exception ex) {

			log.error("Unexpected error during password reset", ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Unable to reset password");
		}
	}
}