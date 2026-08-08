package com.shopsphere_auth_service.controller;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.shopsphere_auth_service.config.JwtService;
import com.shopsphere_common_dtos.userservice.LoginRequest;
import com.shopsphere_common_dtos.userservice.UserResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

	private static final Logger log = LoggerFactory.getLogger(AuthController.class);

	private final JwtService jwtService;
	private final WebClient.Builder webClientBuilder;

	public AuthController(JwtService jwtService, WebClient.Builder webClientBuilder) {

		this.jwtService = jwtService;
		this.webClientBuilder = webClientBuilder;
	}

	// 1. Login
	@PostMapping("/login")
	public ResponseEntity<?> loginUser(@Valid @RequestBody LoginRequest request) {

		log.info("Login request received. email={}", request.getEmail());

		try {

			log.info("Validating user credentials through User Service. email={}", request.getEmail());

			UserResponse userResponse = webClientBuilder.build().post()
					.uri("http://SHOPSPHERE-USER-SERVICE/api/v1/users/login").bodyValue(request).retrieve()
					.bodyToMono(UserResponse.class).block();

			if (userResponse == null) {

				log.warn("User Service returned empty response. email={}", request.getEmail());

				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid username or password");
			}

			log.info("User authentication successful. userId={}, email={}, role={}", userResponse.getId(),
					userResponse.getEmail(), userResponse.getRole());

			// Generate JWT
			String token = jwtService.generateToken(userResponse.getId(), userResponse.getEmail(),
					userResponse.getRole());

			log.info("JWT generated successfully. userId={}", userResponse.getId());

			// Store JWT in HttpOnly cookie
			ResponseCookie cookie = ResponseCookie.from("token", token).httpOnly(true).secure(false) // true in
																										// production
																										// with HTTPS
					.path("/").maxAge(Duration.ofHours(24)).build();

			log.info("JWT stored in HttpOnly cookie. userId={}, expiration=24h", userResponse.getId());

			// Do not return JWT in JSON
			UserResponse response = new UserResponse(null, userResponse.getId(), userResponse.getEmail(),
					userResponse.getRole());

			log.info("Login completed successfully. userId={}", userResponse.getId());

			return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body(response);

		} catch (WebClientResponseException ex) {

			log.warn("Login failed. email={}, status={}", request.getEmail(), ex.getStatusCode());

			log.debug("User Service error response: {}", ex.getResponseBodyAsString());

			return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.APPLICATION_JSON)
					.body(ex.getResponseBodyAsString());

		} catch (Exception ex) {

			log.error("Unexpected error during login. email={}", request.getEmail(), ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Login failed due to an internal server error");
		}
	}

	// 2. Logout
	@PostMapping("/logout")
	public ResponseEntity<?> logout() {

		log.info("Logout request received by Auth Service");

		try {

			ResponseCookie cookie = ResponseCookie.from("token", "").httpOnly(true).secure(false) // true in production
																									// with HTTPS
					.path("/").maxAge(Duration.ZERO).build();

			log.info("JWT cookie cleared successfully");

			return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body("Logout successful");

		} catch (Exception ex) {

			log.error("Unexpected error during logout", ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Logout failed");
		}
	}
}
