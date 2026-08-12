package com.shopsphere_client_service.user_service.controllers;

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

import com.shopsphere_common_dtos.userservice.LoginRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/client")
public class ClientLoginController {

	private static final Logger log = LoggerFactory.getLogger(ClientLoginController.class);

	private final WebClient webClient;

	public ClientLoginController(WebClient.Builder builder) {

		this.webClient = builder.baseUrl("http://SHOPSPHERE-API-GATEWAY-SERVICE").build();

		log.info("ClientLoginController initialized");
	}

	// ============================================================
	// 1. LOGIN
	// ============================================================

	@PostMapping("/login")
	public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {

		log.info("========================================");
		log.info("CLIENT LOGIN API HIT");
		log.info("Login request received. Email={}", loginRequest.getEmail());

		try {

			log.info("Forwarding login request to Auth Service through API Gateway");

			ResponseEntity<Object> response = webClient.post().uri("/api/v1/auth/login").bodyValue(loginRequest)
					.retrieve().toEntity(Object.class).block();

			log.info("Auth Service login response received. Status={}",
					response != null ? response.getStatusCode() : "null");

			if (response != null) {

				log.info("Login response headers received from Auth Service. Set-Cookie count={}",
						response.getHeaders().get("Set-Cookie") != null ? response.getHeaders().get("Set-Cookie").size()
								: 0);
			}

			log.info("CLIENT LOGIN API COMPLETED");
			log.info("========================================");

			return response;

		} catch (WebClientResponseException ex) {

			log.warn("Login failed through Auth Service. Status={}, Email={}", ex.getStatusCode(),
					loginRequest.getEmail());

			log.debug("Auth Service error response: {}", ex.getResponseBodyAsString());

			return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.TEXT_PLAIN)
					.body(ex.getResponseBodyAsString());

		} catch (Exception ex) {

			log.error("Unexpected error during client login. Email={}", loginRequest.getEmail(), ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Login failed");
		}
	}

	// ============================================================
	// 2. REFRESH ACCESS TOKEN
	// ============================================================
	@PostMapping("/refresh")
	public ResponseEntity<?> refreshAccessToken(
			@CookieValue(name = "refreshToken", required = false) String refreshToken) {

		log.info("========================================");
		log.info("CLIENT REFRESH TOKEN API HIT");

		if (refreshToken == null || refreshToken.isBlank()) {

			log.warn("Refresh token missing from client request");

			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Refresh token missing");
		}

		log.info("Refresh token received from client cookie");

		try {

			log.info("Forwarding refresh request to Auth Service through API Gateway");

			ResponseEntity<String> response = webClient.post().uri("/api/v1/auth/refresh")
					.cookie("refreshToken", refreshToken).retrieve().toEntity(String.class).block();

			if (response == null) {

				log.warn("Auth Service returned null response");

				return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Refresh failed");
			}

			log.info("Auth Service refresh response received. Status={}", response.getStatusCode());

			// ----------------------------------------------------
			// Forward ALL Set-Cookie headers
			// ----------------------------------------------------

			ResponseEntity.BodyBuilder responseBuilder = ResponseEntity.status(response.getStatusCode());

			var setCookies = response.getHeaders().get(HttpHeaders.SET_COOKIE);

			if (setCookies != null && !setCookies.isEmpty()) {

				log.info("Auth Service returned {} Set-Cookie header(s)", setCookies.size());

				for (String cookie : setCookies) {

					log.info("Forwarding Set-Cookie header to client");

					responseBuilder.header(HttpHeaders.SET_COOKIE, cookie);
				}

			} else {

				log.warn("Auth Service did not return Set-Cookie header");
			}

			// ----------------------------------------------------
			// Return Auth Service response body
			// ----------------------------------------------------

			log.info("Auth Service response body: {}", response.getBody());

			log.info("CLIENT REFRESH TOKEN API COMPLETED");
			log.info("========================================");

			return responseBuilder.body(response.getBody());

		} catch (WebClientResponseException ex) {

			log.warn("Auth Service refresh request failed. Status={}", ex.getStatusCode());

			log.warn("Auth Service error response: {}", ex.getResponseBodyAsString());

			return ResponseEntity.status(ex.getStatusCode()).body(ex.getResponseBodyAsString());

		} catch (Exception ex) {

			log.error("Unexpected error during refresh request", ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Token refresh failed");
		}
	}

}