package com.shopsphere_auth_service.controller;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.shopsphere_auth_service.config.JwtService;
import com.shopsphere_auth_service.entity.RefreshToken;
import com.shopsphere_auth_service.service.RefreshTokenService;
import com.shopsphere_common_dtos.userservice.LoginRequest;
import com.shopsphere_common_dtos.userservice.UserResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

	private static final Logger log = LoggerFactory.getLogger(AuthController.class);

	private final JwtService jwtService;
	private final WebClient.Builder webClientBuilder;
	private final RefreshTokenService refreshTokenService;

	public AuthController(JwtService jwtService, WebClient.Builder webClientBuilder,
			RefreshTokenService refreshTokenService) {

		this.jwtService = jwtService;
		this.webClientBuilder = webClientBuilder;
		this.refreshTokenService = refreshTokenService;
	}

	// ============================================================
	// 1. LOGIN
	// ============================================================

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

			// ====================================================
			// Generate Access Token
			// ====================================================

			String accessToken = jwtService.generateToken(userResponse.getId(), userResponse.getEmail(),
					userResponse.getRole());

			log.info("Access JWT generated successfully. userId={}", userResponse.getId());

			// ====================================================
			// Generate Refresh Token
			// ====================================================

			RefreshToken refreshToken = refreshTokenService.createRefreshToken(userResponse.getId());

			log.info("Refresh token generated successfully. userId={}", userResponse.getId());

			// ====================================================
			// Access Token Cookie
			// ====================================================

			ResponseCookie accessCookie = ResponseCookie.from("accessToken", accessToken).httpOnly(true).secure(false) // true
																														// in
																														// production
																														// with
																														// HTTPS
					.path("/").maxAge(Duration.ofMinutes(15)).build();

			// ====================================================
			// Refresh Token Cookie
			// ====================================================

			ResponseCookie refreshCookie = ResponseCookie.from("refreshToken", refreshToken.getToken()).httpOnly(true)
					.secure(false) // true in production with HTTPS
					.path("/").maxAge(Duration.ofDays(30)).build();

			log.info("Authentication cookies created. userId={}, accessToken=15m, refreshToken=30d",
					userResponse.getId());

			// ====================================================
			// Do not return tokens in JSON
			// ====================================================

			UserResponse response = new UserResponse(null, userResponse.getId(), userResponse.getEmail(),
					userResponse.getRole());

			log.info("Login completed successfully. userId={}", userResponse.getId());

			HttpHeaders headers = new HttpHeaders();

			headers.add(HttpHeaders.SET_COOKIE, accessCookie.toString());
			headers.add(HttpHeaders.SET_COOKIE, refreshCookie.toString());

			return ResponseEntity.ok().headers(headers).body(response);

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

	// ============================================================
	// 2. REFRESH ACCESS TOKEN
	// ============================================================
	@PostMapping("/refresh")
	public ResponseEntity<?> refreshAccessToken(
			@CookieValue(name = "refreshToken", required = false) String refreshTokenValue) {

		log.info("========================================");
		log.info("AUTH SERVICE REFRESH TOKEN API HIT");

		try {

			// ----------------------------------------------------
			// Check refresh token exists
			// ----------------------------------------------------

			if (refreshTokenValue == null || refreshTokenValue.isBlank()) {

				log.warn("Refresh token missing from request");

				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Refresh token missing");
			}

			log.info("Refresh token received from client");

			// ----------------------------------------------------
			// Find refresh token in database
			// ----------------------------------------------------

			RefreshToken refreshToken = refreshTokenService.findByToken(refreshTokenValue).orElse(null);

			if (refreshToken == null) {

				log.warn("Refresh token not found in database");

				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid refresh token");
			}

			log.info("Refresh token found. userId={}, expiryDate={}", refreshToken.getUserId(),
					refreshToken.getExpiryDate());

			// ----------------------------------------------------
			// Check expiration
			// ----------------------------------------------------

			if (refreshTokenService.isExpired(refreshToken)) {

				log.warn("Refresh token expired. userId={}", refreshToken.getUserId());

				refreshTokenService.deleteByToken(refreshTokenValue);

				log.info("Expired refresh token deleted");

				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Refresh token expired");
			}

			Long userId = refreshToken.getUserId();

			log.info("Refresh token valid. userId={}", userId);

			// ----------------------------------------------------
			// Get current user information
			// ----------------------------------------------------

			log.info("Requesting user information from User Service. userId={}", userId);

			UserResponse userResponse = webClientBuilder.build().get()
					.uri("http://SHOPSPHERE-USER-SERVICE/api/v1/users/exists/{userId}", userId).retrieve()
					.bodyToMono(UserResponse.class).block();

			// ----------------------------------------------------
			// Check user
			// ----------------------------------------------------

			if (userResponse == null) {

				log.warn("User not found during token refresh. userId={}", userId);

				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not found");
			}

			log.info("User found. userId={}, email={}, role={}", userResponse.getId(), userResponse.getEmail(),
					userResponse.getRole());

			// ----------------------------------------------------
			// Generate NEW Access Token
			// ----------------------------------------------------

			String newAccessToken = jwtService.generateToken(userResponse.getId(), userResponse.getEmail(),
					userResponse.getRole());

			log.info("New access token generated. userId={}", userId);

			// ----------------------------------------------------
			// Replace Access Token Cookie
			// ----------------------------------------------------

			ResponseCookie accessCookie = ResponseCookie.from("accessToken", newAccessToken).httpOnly(true)
					.secure(false) // true in production with HTTPS
					.path("/").maxAge(Duration.ofMinutes(15)).build();

			log.info("New access token cookie created. userId={}", userId);

			log.info("Access token refreshed successfully. userId={}", userId);
			log.info("========================================");

			return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, accessCookie.toString())
					.body("Access token refreshed successfully");

		} catch (WebClientResponseException ex) {

			log.warn("User Service failed during token refresh. status={}", ex.getStatusCode());

			log.debug("User Service response: {}", ex.getResponseBodyAsString());

			return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.APPLICATION_JSON)
					.body(ex.getResponseBodyAsString());

		} catch (Exception ex) {

			log.error("Unexpected error during token refresh", ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Token refresh failed");
		}
	}

	// ============================================================
	// 3. LOGOUT
	// ============================================================

	@PostMapping("/logout")
	public ResponseEntity<?> logout(@CookieValue(name = "refreshToken", required = false) String refreshTokenValue) {

		log.info("Logout request received by Auth Service");

		try {

			// ----------------------------------------------------
			// Delete refresh token from database
			// ----------------------------------------------------

			if (refreshTokenValue != null && !refreshTokenValue.isBlank()) {

				refreshTokenService.deleteByToken(refreshTokenValue);

				log.info("Refresh token deleted during logout");
			}

			// ----------------------------------------------------
			// Clear Access Token Cookie
			// ----------------------------------------------------

			ResponseCookie accessCookie = ResponseCookie.from("accessToken", "").httpOnly(true).secure(false) // true in
																												// production
																												// with
																												// HTTPS
					.path("/").maxAge(Duration.ZERO).build();

			// ----------------------------------------------------
			// Clear Refresh Token Cookie
			// ----------------------------------------------------

			ResponseCookie refreshCookie = ResponseCookie.from("refreshToken", "").httpOnly(true).secure(false) // true
																												// in
																												// production
																												// with
																												// HTTPS
					.path("/").maxAge(Duration.ZERO).build();

			log.info("Authentication cookies cleared successfully");

			return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, accessCookie.toString())
					.header(HttpHeaders.SET_COOKIE, refreshCookie.toString()).body("Logout successful");

		} catch (Exception ex) {

			log.error("Unexpected error during logout", ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Logout failed");
		}
	}
}
