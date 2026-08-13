package com.shopsphere_auth_service.admin.controllers;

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
import com.shopsphere_common_dtos.admin_service.AdminLoginRequest;
import com.shopsphere_common_dtos.admin_service.AdminLoginResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth/admin")
public class AdminAuthLoginAndLogoutController {

	private static final Logger log = LoggerFactory.getLogger(AdminAuthLoginAndLogoutController.class);

	private final JwtService jwtService;

	private final WebClient.Builder webClientBuilder;

	private final RefreshTokenService refreshTokenService;

	public AdminAuthLoginAndLogoutController(JwtService jwtService, WebClient.Builder webClientBuilder,
			RefreshTokenService refreshTokenService) {

		this.jwtService = jwtService;
		this.webClientBuilder = webClientBuilder;
		this.refreshTokenService = refreshTokenService;
	}

	// ============================================================
	// 1. ADMIN LOGIN
	// ============================================================

	@PostMapping("/login")
	public ResponseEntity<?> loginAdmin(@Valid @RequestBody AdminLoginRequest request) {

		log.info("========================================");
		log.info("ADMIN LOGIN REQUEST RECEIVED. email={}", request.getEmail());

		try {

			// ----------------------------------------------------
			// Validate admin credentials
			// ----------------------------------------------------

			log.info("Validating admin credentials through Admin Service. email={}", request.getEmail());

			AdminLoginResponse adminResponse = webClientBuilder.build().post()
					.uri("http://SHOPSPHERE-ADMIN-SERVICE/api/v1/admin/login").bodyValue(request).retrieve()
					.bodyToMono(AdminLoginResponse.class).block();

			if (adminResponse == null) {

				log.warn("Admin Service returned empty response. email={}", request.getEmail());

				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid username or password");
			}

			log.info("Admin authentication successful. adminId={}, email={}, role={}", adminResponse.getId(),
					adminResponse.getEmail(), adminResponse.getRole());

			// ====================================================
			// Generate Access Token
			// ====================================================

			String accessToken = jwtService.generateToken(adminResponse.getId(), adminResponse.getEmail(),
					adminResponse.getRole());

			log.info("Admin access JWT generated successfully. adminId={}", adminResponse.getId());

			// ====================================================
			// Generate Refresh Token
			// ====================================================

			RefreshToken refreshToken = refreshTokenService.createRefreshToken(adminResponse.getId());

			log.info("Admin refresh token generated successfully. adminId={}", adminResponse.getId());

			// ====================================================
			// Access Token Cookie
			// ====================================================

			ResponseCookie accessCookie = ResponseCookie.from("accessToken", accessToken).httpOnly(true).secure(false)
					.path("/").maxAge(Duration.ofMinutes(15)).build();

			// ====================================================
			// Refresh Token Cookie
			// ====================================================

			ResponseCookie refreshCookie = ResponseCookie.from("refreshToken", refreshToken.getToken()).httpOnly(true)
					.secure(false).path("/").maxAge(Duration.ofDays(30)).build();

			log.info("Admin authentication cookies created. adminId={}, accessToken=15m, refreshToken=30d",
					adminResponse.getId());

			// ====================================================
			// Admin Login Response
			// ====================================================

			AdminLoginResponse response = new AdminLoginResponse(adminResponse.getId(), adminResponse.getName(),
					adminResponse.getEmail(), adminResponse.getPhone(), adminResponse.getRole());

			HttpHeaders headers = new HttpHeaders();

			headers.add(HttpHeaders.SET_COOKIE, accessCookie.toString());

			headers.add(HttpHeaders.SET_COOKIE, refreshCookie.toString());

			log.info("Admin login completed successfully. adminId={}", adminResponse.getId());

			log.info("========================================");

			return ResponseEntity.ok().headers(headers).body(response);

		} catch (WebClientResponseException ex) {

			log.warn("Admin login failed. email={}, status={}", request.getEmail(), ex.getStatusCode());

			log.debug("Admin Service error response: {}", ex.getResponseBodyAsString());

			return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.APPLICATION_JSON)
					.body(ex.getResponseBodyAsString());

		} catch (Exception ex) {

			log.error("Unexpected error during admin login. email={}", request.getEmail(), ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Admin login failed due to an internal server error");
		}
	}

	// ============================================================
	// 2. ADMIN REFRESH ACCESS TOKEN
	// ============================================================

	@PostMapping("/refresh")
	public ResponseEntity<?> refreshAccessToken(
			@CookieValue(name = "refreshToken", required = false) String refreshTokenValue) {

		log.info("========================================");
		log.info("ADMIN AUTH REFRESH TOKEN API HIT");

		try {

			if (refreshTokenValue == null || refreshTokenValue.isBlank()) {

				log.warn("Admin refresh token missing from request");

				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Refresh token missing");
			}

			log.info("Admin refresh token received from client");

			RefreshToken refreshToken = refreshTokenService.findByToken(refreshTokenValue).orElse(null);

			if (refreshToken == null) {

				log.warn("Admin refresh token not found in database");

				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid refresh token");
			}

			log.info("Admin refresh token found. adminId={}, expiryDate={}", refreshToken.getUserId(),
					refreshToken.getExpiryDate());

			if (refreshTokenService.isExpired(refreshToken)) {

				log.warn("Admin refresh token expired. adminId={}", refreshToken.getUserId());

				refreshTokenService.deleteByToken(refreshTokenValue);

				log.info("Expired admin refresh token deleted");

				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Refresh token expired");
			}

			Long adminId = refreshToken.getUserId();

			log.info("Admin refresh token valid. adminId={}", adminId);

			// ----------------------------------------------------
			// Get current admin information
			// ----------------------------------------------------

			log.info("Requesting admin information from Admin Service. adminId={}", adminId);

			AdminLoginResponse adminResponse = webClientBuilder.build().get()
					.uri("http://SHOPSPHERE-ADMIN-SERVICE/api/v1/admin/exists/{adminId}", adminId).retrieve()
					.bodyToMono(AdminLoginResponse.class).block();

			if (adminResponse == null) {

				log.warn("Admin not found during token refresh. adminId={}", adminId);

				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Admin not found");
			}

			log.info("Admin found. adminId={}, email={}, role={}", adminResponse.getId(), adminResponse.getEmail(),
					adminResponse.getRole());

			// ----------------------------------------------------
			// Generate new Access Token
			// ----------------------------------------------------

			String newAccessToken = jwtService.generateToken(adminResponse.getId(), adminResponse.getEmail(),
					adminResponse.getRole());

			log.info("New admin access token generated. adminId={}", adminId);

			ResponseCookie accessCookie = ResponseCookie.from("accessToken", newAccessToken).httpOnly(true)
					.secure(false).path("/").maxAge(Duration.ofMinutes(15)).build();

			log.info("New admin access token cookie created. adminId={}", adminId);

			log.info("Admin access token refreshed successfully. adminId={}", adminId);

			log.info("========================================");

			return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, accessCookie.toString())
					.body("Access token refreshed successfully");

		} catch (WebClientResponseException ex) {

			log.warn("Admin Service failed during token refresh. status={}", ex.getStatusCode());

			log.debug("Admin Service response: {}", ex.getResponseBodyAsString());

			return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.APPLICATION_JSON)
					.body(ex.getResponseBodyAsString());

		} catch (Exception ex) {

			log.error("Unexpected error during admin token refresh", ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Admin token refresh failed");
		}
	}

	// ============================================================
	// 3. ADMIN LOGOUT
	// ============================================================

	@PostMapping("/logout")
	public ResponseEntity<?> logout(@CookieValue(name = "refreshToken", required = false) String refreshTokenValue) {

		log.info("========================================");
		log.info("ADMIN LOGOUT REQUEST RECEIVED");

		try {

			if (refreshTokenValue != null && !refreshTokenValue.isBlank()) {

				refreshTokenService.deleteByToken(refreshTokenValue);

				log.info("Admin refresh token deleted during logout");

			} else {

				log.warn("No refreshToken cookie received during admin logout");
			}

			ResponseCookie accessCookie = ResponseCookie.from("accessToken", "").httpOnly(true).secure(false).path("/")
					.maxAge(Duration.ZERO).build();

			ResponseCookie refreshCookie = ResponseCookie.from("refreshToken", "").httpOnly(true).secure(false)
					.path("/").maxAge(Duration.ZERO).build();

			log.info("Admin authentication cookies cleared successfully");

			log.info("ADMIN LOGOUT COMPLETED");
			log.info("========================================");

			return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, accessCookie.toString())
					.header(HttpHeaders.SET_COOKIE, refreshCookie.toString()).body("Logout successful");

		} catch (Exception ex) {

			log.error("Unexpected error during admin logout", ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Logout failed");
		}
	}
}