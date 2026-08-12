package com.shopsphere_client_service.user_service.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

import com.shopsphere_common_dtos.userservice.ForgotPasswordRequest;
import com.shopsphere_common_dtos.userservice.ResetPasswordRequest;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/client")
public class ClientAuthController {

	private static final Logger log = LoggerFactory.getLogger(ClientAuthController.class);

	private final WebClient.Builder webClientBuilder;

	private static final String API_GATEWAY_SERVICE_NAME = "shopsphere-api-gateway-service";

	private static final String FORGOT_PASSWORD_PATH = "/api/v1/auth/forgot-password";

	private static final String RESET_PASSWORD_PATH = "/api/v1/auth/reset-password";

	public ClientAuthController(WebClient.Builder webClientBuilder) {
		this.webClientBuilder = webClientBuilder;
	}

	// ============================================================
	// FORGOT PASSWORD
	// ============================================================

	@PostMapping("/forgot-password")
	public Mono<ResponseEntity<String>> forgotPassword(@RequestBody ForgotPasswordRequest request) {

		log.info("========================================");
		log.info("CLIENT FORGOT PASSWORD API HIT");

		if (request == null || request.getEmail() == null || request.getEmail().isBlank()) {

			log.warn("Email is missing");

			return Mono.just(ResponseEntity.badRequest().body("Email is required"));
		}

		log.info("Forwarding forgot password request to API Gateway");

		return webClientBuilder.build().post().uri("lb://" + API_GATEWAY_SERVICE_NAME + FORGOT_PASSWORD_PATH)
				.bodyValue(request).retrieve().toEntity(String.class)

				.doOnSuccess(response -> {

					log.info("Forgot password request completed. status={}", response.getStatusCode());

					log.info("CLIENT FORGOT PASSWORD API COMPLETED");
				})

				.doOnError(error -> {

					log.error("Failed to call forgot password API", error);
				})

				.onErrorResume(error -> {

					log.error("Returning error response from Client Service", error);

					return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
							.body("Unable to process forgot password request"));
				});
	}

	// ============================================================
	// RESET PASSWORD
	// ============================================================

	@PostMapping("/reset-password")
	public Mono<ResponseEntity<String>> resetPassword(@RequestBody ResetPasswordRequest request) {

		log.info("========================================");
		log.info("CLIENT RESET PASSWORD API HIT");

		if (request == null || request.getToken() == null || request.getToken().isBlank()
				|| request.getNewPassword() == null || request.getNewPassword().isBlank()) {

			log.warn("Token or new password is missing");

			return Mono.just(ResponseEntity.badRequest().body("Token and new password are required"));
		}

		log.info("Forwarding reset password request to API Gateway");

		return webClientBuilder.build().post().uri("lb://" + API_GATEWAY_SERVICE_NAME + RESET_PASSWORD_PATH)
				.bodyValue(request).retrieve().toEntity(String.class)

				.doOnSuccess(response -> {

					log.info("Reset password request completed. status={}", response.getStatusCode());

					log.info("CLIENT RESET PASSWORD API COMPLETED");
				})

				.doOnError(error -> {

					log.error("Failed to call reset password API", error);
				})

				.onErrorResume(error -> {

					log.error("Returning error response from Client Service", error);

					return Mono.just(
							ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Unable to reset password"));
				});
	}
}