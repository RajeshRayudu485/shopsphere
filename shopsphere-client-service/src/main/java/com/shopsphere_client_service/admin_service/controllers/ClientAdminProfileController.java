package com.shopsphere_client_service.admin_service.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClient.Builder;

import com.shopsphere_common_dtos.admin_service.AdminProfileResponse;
import com.shopsphere_common_dtos.admin_service.AdminProfileUpdateRequest;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/client/admin")
public class ClientAdminProfileController {

	private static final Logger log = LoggerFactory.getLogger(ClientAdminProfileController.class);

	private final WebClient.Builder webClientBuilder;

	private static final String API_GATEWAY_SERVICE_NAME = "shopsphere-api-gateway-service";

	private static final String ADMIN_PROFILE_PATH_ON_GATEWAY = "/api/v1/admin/profile";

	public ClientAdminProfileController(Builder webClientBuilder) {
		this.webClientBuilder = webClientBuilder;
	}

	// ============================================================
	// GET ADMIN PROFILE
	// ============================================================

	@GetMapping("/profile")
	public Mono<ResponseEntity<String>> getAdminProfile(
			@CookieValue(name = "accessToken", required = false) String accessToken) {

		log.info("========================================");
		log.info("CLIENT ADMIN PROFILE API HIT");

		if (accessToken == null || accessToken.isBlank()) {

			log.warn("Access token cookie is missing");

			return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Access token missing"));
		}

		log.info("Access token received from browser cookie");
		log.info("Forwarding admin profile request to API Gateway");

		return webClientBuilder.build().get().uri("lb://SHOPSPHERE-API-GATEWAY-SERVICE/api/v1/admin/profile")
				.header(HttpHeaders.COOKIE, "accessToken=" + accessToken).retrieve().toEntity(String.class)

				.doOnSuccess(
						response -> log.info("Admin profile fetched successfully. status={}", response.getStatusCode()))

				.doOnError(error -> log.error("Failed to fetch admin profile", error))

				.onErrorResume(error -> Mono.just(
						ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error fetching admin profile")));
	}

	// ============================================================
	// PUT ADMIN PROFILE
	// ============================================================

	@PutMapping("/profile")
	public Mono<ResponseEntity<AdminProfileResponse>> updateAdminProfile(
			@CookieValue(name = "accessToken", required = false) String accessToken,
			@RequestBody AdminProfileUpdateRequest request) {

		log.info("========================================");
		log.info("CLIENT UPDATE ADMIN PROFILE API HIT");

		if (accessToken == null || accessToken.isBlank()) {

			log.warn("Access token cookie is missing");

			return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
		}

		log.info("Access token received from browser cookie");

		log.info("Updating admin profile using PUT");

		log.info("Admin profile update request received. name={}, email={}, phone={}", request.getName(),
				request.getEmail(), request.getPhone());

		log.info("Forwarding PUT admin profile request to API Gateway");

		return webClientBuilder.build().put().uri("lb://" + API_GATEWAY_SERVICE_NAME + ADMIN_PROFILE_PATH_ON_GATEWAY)
				.header(HttpHeaders.COOKIE, "accessToken=" + accessToken).bodyValue(request).retrieve()
				.toEntity(AdminProfileResponse.class)

				.doOnSuccess(response -> {

					log.info("Admin profile updated successfully using PUT. status={}", response.getStatusCode());

					log.debug("Updated admin profile response: {}", response.getBody());

					log.info("CLIENT UPDATE ADMIN PROFILE API COMPLETED");
				})

				.doOnError(error -> {

					log.error("Failed to update admin profile using PUT", error);
				})

				.onErrorResume(error -> {

					log.error("Returning error response from Client Service", error);

					return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
				});
	}

	// ============================================================
	// PATCH ADMIN PROFILE
	// ============================================================

	@PatchMapping("/profile")
	public Mono<ResponseEntity<AdminProfileResponse>> patchAdminProfile(
			@CookieValue(name = "accessToken", required = false) String accessToken,
			@RequestBody AdminProfileUpdateRequest request) {

		log.info("========================================");
		log.info("CLIENT PATCH ADMIN PROFILE API HIT");

		if (accessToken == null || accessToken.isBlank()) {

			log.warn("Access token cookie is missing");

			return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
		}

		log.info("Access token received from browser cookie");

		log.info("Updating admin profile using PATCH");

		log.info("Admin profile patch request received. name={}, email={}, phone={}", request.getName(),
				request.getEmail(), request.getPhone());

		log.info("Forwarding PATCH admin profile request to API Gateway");

		return webClientBuilder.build().patch().uri("lb://" + API_GATEWAY_SERVICE_NAME + ADMIN_PROFILE_PATH_ON_GATEWAY)
				.header(HttpHeaders.COOKIE, "accessToken=" + accessToken).bodyValue(request).retrieve()
				.toEntity(AdminProfileResponse.class)

				.doOnSuccess(response -> {

					log.info("Admin profile patched successfully. status={}", response.getStatusCode());

					log.debug("Patched admin profile response: {}", response.getBody());

					log.info("CLIENT PATCH ADMIN PROFILE API COMPLETED");
				})

				.doOnError(error -> {

					log.error("Failed to patch admin profile", error);
				})

				.onErrorResume(error -> {

					log.error("Returning error response from Client Service", error);

					return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
				});
	}
}