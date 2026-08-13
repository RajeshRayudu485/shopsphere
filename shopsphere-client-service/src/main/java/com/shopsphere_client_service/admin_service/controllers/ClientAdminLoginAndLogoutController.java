package com.shopsphere_client_service.admin_service.controllers;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.shopsphere_common_dtos.admin_service.AdminLoginRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/client/admin")
public class ClientAdminLoginAndLogoutController {

	private static final Logger logger = LoggerFactory.getLogger(ClientAdminLoginAndLogoutController.class);

	private final WebClient webClient;

	public ClientAdminLoginAndLogoutController(WebClient.Builder builder) {

		this.webClient = builder.baseUrl("http://SHOPSPHERE-API-GATEWAY-SERVICE").build();

		logger.info("ClientAdminLoginAndLogoutController initialized");
	}

	// ============================================================
	// 1. ADMIN LOGIN
	// ============================================================

	@PostMapping("/login")
	public ResponseEntity<?> login(@Valid @RequestBody AdminLoginRequest loginRequest) {

		logger.info("========================================");
		logger.info("CLIENT ADMIN LOGIN API HIT");

		logger.info("Admin login request received. Email={}", loginRequest.getEmail());

		try {

			logger.info("Forwarding admin login request to Auth Service through API Gateway");

			ResponseEntity<Object> response = webClient.post().uri("/api/v1/auth/admin/login").bodyValue(loginRequest)
					.retrieve().toEntity(Object.class).block();

			logger.info("Admin Auth Service login response received. Status={}",
					response != null ? response.getStatusCode() : "null");

			if (response != null) {

				logger.info("Admin login response headers received. Set-Cookie count={}",
						response.getHeaders().get(HttpHeaders.SET_COOKIE) != null
								? response.getHeaders().get(HttpHeaders.SET_COOKIE).size()
								: 0);
			}

			logger.info("CLIENT ADMIN LOGIN API COMPLETED");
			logger.info("========================================");

			return response;

		} catch (WebClientResponseException ex) {

			logger.warn("Admin login failed through Auth Service. Status={}, Email={}", ex.getStatusCode(),
					loginRequest.getEmail());

			logger.debug("Admin Auth Service error response: {}", ex.getResponseBodyAsString());

			return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.TEXT_PLAIN)
					.body(ex.getResponseBodyAsString());

		} catch (Exception ex) {

			logger.error("Unexpected error during admin login. Email={}", loginRequest.getEmail(), ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Admin login failed");
		}
	}

	// ============================================================
	// 2. ADMIN REFRESH ACCESS TOKEN
	// ============================================================

	@PostMapping("/refresh")
	public ResponseEntity<?> refreshAccessToken(
			@CookieValue(name = "refreshToken", required = false) String refreshToken) {

		logger.info("========================================");
		logger.info("CLIENT ADMIN REFRESH TOKEN API HIT");

		if (refreshToken == null || refreshToken.isBlank()) {

			logger.warn("Refresh token missing from admin client request");

			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Refresh token missing");
		}

		logger.info("Admin refresh token received from client cookie");

		try {

			logger.info("Forwarding admin refresh request to Auth Service through API Gateway");

			ResponseEntity<String> response = webClient.post().uri("/api/v1/auth/admin/refresh")
					.cookie("refreshToken", refreshToken).retrieve().toEntity(String.class).block();

			if (response == null) {

				logger.warn("Admin Auth Service returned null refresh response");

				return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Refresh failed");
			}

			logger.info("Admin Auth Service refresh response received. Status={}", response.getStatusCode());

			ResponseEntity.BodyBuilder responseBuilder = ResponseEntity.status(response.getStatusCode());

			var setCookies = response.getHeaders().get(HttpHeaders.SET_COOKIE);

			if (setCookies != null && !setCookies.isEmpty()) {

				logger.info("Admin Auth Service returned {} Set-Cookie header(s)", setCookies.size());

				for (String cookie : setCookies) {

					logger.info("Forwarding Set-Cookie header to admin client");

					responseBuilder.header(HttpHeaders.SET_COOKIE, cookie);
				}

			} else {

				logger.warn("Admin Auth Service did not return Set-Cookie header");
			}

			logger.info("Admin Auth Service refresh response body: {}", response.getBody());

			logger.info("CLIENT ADMIN REFRESH TOKEN API COMPLETED");

			logger.info("========================================");

			return responseBuilder.body(response.getBody());

		} catch (WebClientResponseException ex) {

			logger.warn("Admin Auth Service refresh request failed. Status={}", ex.getStatusCode());

			logger.warn("Admin Auth Service error response: {}", ex.getResponseBodyAsString());

			return ResponseEntity.status(ex.getStatusCode()).body(ex.getResponseBodyAsString());

		} catch (Exception ex) {

			logger.error("Unexpected error during admin refresh request", ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Admin token refresh failed");
		}
	}

	// ============================================================
	// 3. ADMIN LOGOUT
	// ============================================================

	@PostMapping("/logout")
	public ResponseEntity<?> logout(@CookieValue(name = "refreshToken", required = false) String refreshTokenValue) {

		logger.info("========================================");
		logger.info("CLIENT ADMIN LOGOUT API HIT");

		try {

			if (refreshTokenValue == null || refreshTokenValue.isBlank()) {

				logger.warn("No refreshToken cookie received from browser");

			} else {

				logger.info("Refresh token received from browser");
			}

			logger.info("Calling Admin Auth Service logout");

			ResponseEntity<String> response = webClient.post().uri("/api/v1/auth/admin/logout")
					.cookie("refreshToken", refreshTokenValue).retrieve().toEntity(String.class).block();

			if (response == null) {

				logger.warn("Admin Auth Service returned null logout response");

				return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Logout failed");
			}

			logger.info("Admin Auth Service logout response received. status={}", response.getStatusCode());

			ResponseEntity.BodyBuilder responseBuilder = ResponseEntity.status(response.getStatusCode());

			var setCookies = response.getHeaders().get(HttpHeaders.SET_COOKIE);

			if (setCookies != null && !setCookies.isEmpty()) {

				for (String cookie : setCookies) {

					logger.info("Forwarding Set-Cookie header to admin client");

					responseBuilder.header(HttpHeaders.SET_COOKIE, cookie);
				}
			}

			logger.info("CLIENT ADMIN LOGOUT API COMPLETED");

			logger.info("========================================");

			return responseBuilder.body(response.getBody());

		} catch (WebClientResponseException ex) {

			logger.warn("Admin Auth Service logout failed. Status={}", ex.getStatusCode());

			logger.debug("Admin Auth Service logout error response: {}", ex.getResponseBodyAsString());

			return ResponseEntity.status(ex.getStatusCode()).body(ex.getResponseBodyAsString());

		} catch (Exception ex) {

			logger.error("Unexpected error during admin logout", ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Logout failed due to an internal server error");
		}
	}
}