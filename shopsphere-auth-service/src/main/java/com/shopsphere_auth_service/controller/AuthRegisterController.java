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
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import com.shopsphere_auth_service.service.OtpRedisService;
import com.shopsphere_common_dtos.userservice.EmailRequest;
import com.shopsphere_common_dtos.userservice.SendOtpRequest;
import com.shopsphere_common_dtos.userservice.UserRegisterRequest;
import com.shopsphere_common_dtos.userservice.VerifyOtpRequest;
import com.shopsphere_common_dtos.userservice.VerifyOtpResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthRegisterController {

	private static final Logger log = LoggerFactory.getLogger(AuthRegisterController.class);

	private final OtpRedisService otpRedisService;
	private final WebClient.Builder webClientBuilder;

	public AuthRegisterController(OtpRedisService otpRedisService, WebClient.Builder webClientBuilder) {

		this.otpRedisService = otpRedisService;
		this.webClientBuilder = webClientBuilder;
	}

	// 1. Send OTP
	@PostMapping("/send-otp")
	public ResponseEntity<?> sendOtp(@Valid @RequestBody SendOtpRequest request) {

		try {

			log.info("Received send OTP request for email: {}", request.getEmail());

			// 1. Check whether email already exists in User Service
			log.info("Calling User Service to check email existence. email={}", request.getEmail());

			Boolean emailExists = webClientBuilder.build().get()
					.uri("http://SHOPSPHERE-USER-SERVICE/api/v1/users/check-email?email={email}", request.getEmail())
					.retrieve().bodyToMono(Boolean.class).block();

			log.info("User Service email check completed. email={}, exists={}", request.getEmail(), emailExists);

			// 2. Stop if email is already registered
			if (Boolean.TRUE.equals(emailExists)) {

				log.warn("Email already registered. email={}", request.getEmail());

				String message = "Email " + request.getEmail() + " is already registered";

				return ResponseEntity.status(HttpStatus.CONFLICT).body(message);
			}

			// 3. Generate OTP and save it in Redis
			log.info("Email is available. Generating OTP. email={}", request.getEmail());

			String otp = otpRedisService.saveGeneratedOtp(request.getEmail());
			System.out.println("============================================== "+otp+" ===================================");

			log.info("OTP generated and saved successfully. email={}", request.getEmail());

			// 4. Prepare request for Notification Service
			EmailRequest emailRequest = new EmailRequest();

			emailRequest.setEmail(request.getEmail());
			emailRequest.setOtp(otp);

			// 5. Send OTP through Notification Service
			log.info("Calling Notification Service to send OTP. email={}", request.getEmail());

			String notificationResponse = webClientBuilder.build().post()
					.uri("http://SHOPSPHERE-NOTIFICATION-SERVICE/api/v1/notifications/send-otp").bodyValue(emailRequest)
					.retrieve().bodyToMono(String.class).block();

			log.info("Notification Service response received. email={}, response={}", request.getEmail(),
					notificationResponse);

			// 6. Return success response
			return ResponseEntity.ok("OTP sent successfully to " + request.getEmail());

		} catch (WebClientResponseException ex) {

			log.error("Service call failed. status={}, response={}", ex.getStatusCode(), ex.getResponseBodyAsString());

			return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.APPLICATION_JSON)
					.body(ex.getResponseBodyAsString());

		} catch (Exception ex) {

			log.error("Unexpected error while sending OTP. email={}", request.getEmail(), ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to send OTP");
		}
	}

	// 2. Verify OTP
	@PostMapping("/verify-otp")
	public ResponseEntity<?> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {

		try {

			log.info("Received OTP verification request. email={}", request.getEmail());

			VerifyOtpResponse response = otpRedisService.verifyOtp(request);

			log.info("OTP verification successful. email={}", request.getEmail());

			return ResponseEntity.ok(response);

		} catch (ResponseStatusException ex) {

			log.warn("OTP verification failed. email={}, reason={}", request.getEmail(), ex.getReason());

			return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.APPLICATION_JSON)
					.body(Map.of("status", ex.getStatusCode().value(), "error",
							((HttpStatus) ex.getStatusCode()).getReasonPhrase(), "message", ex.getReason()));

		} catch (Exception ex) {

			log.error("Unexpected error during OTP verification. email={}", request.getEmail(), ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(Map.of("status", 500, "error", "Internal Server Error", "message", "Something went wrong"));
		}
	}

	// register
	@PostMapping("/register")
	public ResponseEntity<?> registerUser(@Valid @RequestBody UserRegisterRequest request) {

		try {

			log.info("Registration request received. email={}, mobile={}", request.getEmail(),
					request.getPhoneNumber());

			/*
			 * 1. Check whether mobile number is already registered.
			 *
			 * Do this BEFORE checking the verification token.
			 *
			 * If mobile already exists, stop registration immediately. The user does not
			 * need to verify the email for this attempt.
			 */
			Boolean mobileExists = webClientBuilder.build().get()
					.uri("http://SHOPSPHERE-USER-SERVICE/api/v1/users/check-mobile?phoneNumber={phoneNumber}",
							request.getPhoneNumber())
					.retrieve().bodyToMono(Boolean.class).block();

			if (Boolean.TRUE.equals(mobileExists)) {

				log.warn("Registration failed. Mobile number already registered: {}", request.getPhoneNumber());

				return ResponseEntity.status(HttpStatus.CONFLICT).body("Mobile number already registered");
			}

			/*
			 * 2. Validate email verification token.
			 *
			 * IMPORTANT: verifyRegistrationToken() should ONLY check the token. It should
			 * NOT delete the token.
			 */
			boolean isTokenValid = otpRedisService.verifyRegistrationToken(request);

			if (!isTokenValid) {

				log.warn("Email verification failed. Registration blocked. email={}", request.getEmail());

				return ResponseEntity.status(HttpStatus.FORBIDDEN)
						.body("Email verification required before registration");
			}

			log.info("Email verification successful. Calling User Service. email={}", request.getEmail());

			/*
			 * 3. Create user in User Service.
			 */
			String response = webClientBuilder.build().post()
					.uri("http://SHOPSPHERE-USER-SERVICE/api/v1/users/register").bodyValue(request).retrieve()
					.bodyToMono(String.class).block();

			/*
			 * 4. User was successfully created.
			 *
			 * NOW it is safe to delete the verification token.
			 */
			otpRedisService.deleteRegistrationToken(request.getEmail());

			log.info("User registration completed successfully. email={}", request.getEmail());

			return ResponseEntity.status(HttpStatus.CREATED).body(response);

		} catch (WebClientResponseException ex) {

			log.error("User Service registration failed. status={}, response={}", ex.getStatusCode(),
					ex.getResponseBodyAsString());

			/*
			 * IMPORTANT:
			 *
			 * Do NOT delete the verification token here.
			 *
			 * If registration failed in User Service, the user can correct the data and try
			 * again without verifying the email again.
			 */
			return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.APPLICATION_JSON)
					.body(ex.getResponseBodyAsString());

		} catch (Exception ex) {

			log.error("Unexpected error during registration. email={}", request.getEmail(), ex);

			/*
			 * Do NOT delete the verification token here either.
			 */
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Registration failed due to an internal server error");
		}
	}
}