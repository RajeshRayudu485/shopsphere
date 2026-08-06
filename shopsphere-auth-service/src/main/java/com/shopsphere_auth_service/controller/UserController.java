package com.shopsphere_auth_service.controller;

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
import org.springframework.web.reactive.function.client.WebClient.Builder;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import com.shopsphere_auth_service.config.JwtService;
import com.shopsphere_auth_service.service.OtpRedisService;
import com.shopsphere_common_dtos.userservice.LoginRequest;
import com.shopsphere_common_dtos.userservice.SendOtpRequest;
import com.shopsphere_common_dtos.userservice.UserRegisterRequest;
import com.shopsphere_common_dtos.userservice.UserResponse;
import com.shopsphere_common_dtos.userservice.VerifyOtpRequest;
import com.shopsphere_common_dtos.userservice.VerifyOtpResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class UserController {

	private static final Logger log = LoggerFactory.getLogger(UserController.class);

	private final OtpRedisService otpRedisService;
	private final JwtService jwtService;
	private final WebClient.Builder webClientBuilder;

	public UserController(OtpRedisService otpRedisService, JwtService jwtService, Builder webClientBuilder) {
		super();
		this.otpRedisService = otpRedisService;
		this.jwtService = jwtService;
		this.webClientBuilder = webClientBuilder;
	}

	// 1. Send OTP
	@PostMapping("/send-otp")
	public ResponseEntity<?> sendOtp(@Valid @RequestBody SendOtpRequest request) {

		try {

			log.info("Received send OTP request for email: {}", request.getEmail());

			log.info("Calling User Service to check email existence: {}", request.getEmail());

			Boolean emailExists = webClientBuilder.build().get()
					.uri("http://SHOPSPHERE-USER-SERVICE/api/v1/users/check-email?email={email}", request.getEmail())
					.retrieve().bodyToMono(Boolean.class).block();

			log.info("User Service response for email check. Email: {}, Exists: {}", request.getEmail(), emailExists);

			if (Boolean.TRUE.equals(emailExists)) {
				log.warn("Email already registered. OTP generation stopped for email: {}", request.getEmail());

				String message = "Email " + request.getEmail() + " is already registered";

				log.warn("Returning response: [{}]", message);

				return ResponseEntity.status(HttpStatus.CONFLICT).body(message);
			}

			log.info("Email is available. Generating OTP for: {}", request.getEmail());

			otpRedisService.saveGeneratedOtp(request.getEmail());

			log.info("OTP generated and saved successfully for email: {}", request.getEmail());

			return ResponseEntity.ok("OTP sent successfully to " + request.getEmail());

		} catch (WebClientResponseException ex) {

			log.error("User Service call failed. Status: {}, Response: {}", ex.getStatusCode(),
					ex.getResponseBodyAsString());

			return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.APPLICATION_JSON)
					.body(ex.getResponseBodyAsString());
		}
	}

	// 2. Verify OTP
	@PostMapping("/verify-otp")
	public ResponseEntity<?> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {

		try {

			log.info("Received OTP verification request for email: {}", request.getEmail());

			VerifyOtpResponse response = otpRedisService.verifyOtp(request);

			log.info("OTP verification successful for email: {}", request.getEmail());

			return ResponseEntity.ok(response);

		} catch (ResponseStatusException ex) {

			log.warn("OTP verification failed for email: {}. Reason: {}", request.getEmail(), ex.getReason());

			return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.APPLICATION_JSON)
					.body(Map.of("status", ex.getStatusCode().value(), "error",
							((HttpStatus) ex.getStatusCode()).getReasonPhrase(), "message", ex.getReason()));

		} catch (Exception ex) {

			log.error("Unexpected error during OTP verification for email: {}", request.getEmail(), ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(Map.of("status", 500, "error", "Internal Server Error", "message", "Something went wrong"));
		}

	}

	// 3. Register User
	@PostMapping("/register")
	public ResponseEntity<?> registerUser(@Valid @RequestBody UserRegisterRequest request) {

		try {

			log.info("Registration request received for email: {}", request.getEmail());

			// Validate verification token from Redis
			boolean isTokenValid = otpRedisService.verifyRegistrationToken(request);

			if (!isTokenValid) {

				return ResponseEntity.status(HttpStatus.FORBIDDEN)
						.body("Email verification required before registration");
			}

			// Call User Service using WebClient
			String response = webClientBuilder.build().post()
					.uri("http://SHOPSPHERE-USER-SERVICE/api/v1/users/register").bodyValue(request).retrieve()
					.bodyToMono(String.class).block();

			return ResponseEntity.status(HttpStatus.CREATED).body(response);

		} catch (WebClientResponseException ex) {

			return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.APPLICATION_JSON)
					.body(ex.getResponseBodyAsString());
		}
	}

	// 4. Login User
	@PostMapping("/login")
	public ResponseEntity<?> loginUser(@Valid @RequestBody LoginRequest request) {

		try {

			UserResponse userResponse = webClientBuilder.build().post()
					.uri("http://SHOPSPHERE-USER-SERVICE/api/v1/users/login").bodyValue(request).retrieve()
					.bodyToMono(UserResponse.class).block();

			String token = jwtService.generateToken(userResponse.getEmail(), userResponse.getRole());

			UserResponse response = new UserResponse(token, userResponse.getId(), userResponse.getEmail(),
					userResponse.getRole());

			return ResponseEntity.ok(response);

		} catch (WebClientResponseException ex) {

			return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.APPLICATION_JSON)
					.body(ex.getResponseBodyAsString());
		}
	}
}