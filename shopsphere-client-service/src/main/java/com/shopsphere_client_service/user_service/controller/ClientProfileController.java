package com.shopsphere_client_service.user_service.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClient.Builder;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/client")
public class ClientProfileController {

	private static final Logger log = LoggerFactory.getLogger(ClientProfileController.class);

	private final WebClient.Builder webClientBuilder;

	private static final String API_GATEWAY_SERVICE_NAME = "shopsphere-api-gateway-service";

	private static final String USER_PROFILE_PATH_ON_GATEWAY = "/api/v1/users/profile";

	public ClientProfileController(Builder webClientBuilder) {
		this.webClientBuilder = webClientBuilder;
	}

	@GetMapping("/user-profile")
	public Mono<ResponseEntity<String>> getUserProfile(
			@CookieValue(name = "accessToken", required = false) String accessToken) {

		log.info("========================================");
		log.info("CLIENT USER PROFILE API HIT");

		// ============================================================
		// 1. Check access token cookie
		// ============================================================

		if (accessToken == null || accessToken.isBlank()) {

			log.warn("Access token cookie is missing");

			return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Access token missing"));
		}

		log.info("Access token received from browser cookie");

		// ============================================================
		// 2. Forward accessToken cookie to API Gateway
		// ============================================================

		log.info("Forwarding accessToken cookie to API Gateway");

		return webClientBuilder.build().get().uri("lb://" + API_GATEWAY_SERVICE_NAME + USER_PROFILE_PATH_ON_GATEWAY)
				.header(HttpHeaders.COOKIE, "accessToken=" + accessToken).retrieve().toEntity(String.class)

				.doOnSuccess(response -> {

					log.info("User profile fetched successfully. status={}", response.getStatusCode());

					log.info("CLIENT USER PROFILE API COMPLETED");
				})

				.doOnError(error -> {

					log.error("Failed to fetch user profile", error);
				})

				.onErrorResume(error -> {

					log.error("Returning error response from Client Service", error);

					return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
							.body("Error fetching user profile"));
				});
	}
}