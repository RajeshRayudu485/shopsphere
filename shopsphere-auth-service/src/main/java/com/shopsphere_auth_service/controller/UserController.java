
<<<<<<< HEAD
//package com.shopsphere_auth_service.controller;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//import org.springframework.web.reactive.function.client.WebClient;
//
//import com.shopsphere_auth_service.service.OtpRedisService;
//import com.shopsphere_common_dtos.userservice.EmailRequest;
//import com.shopsphere_common_dtos.userservice.UserRegisterRequest;
//import com.shopsphere_common_dtos.userservice.VerifyOtpRequest;
//
//import jakarta.validation.Valid;
//
//@RestController
//@RequestMapping("/api/v1/auth")
//public class UserController {
//
//	private static final Logger log = LoggerFactory.getLogger(UserController.class);
//
//	private final WebClient.Builder webClientBuilder;
//
//	private final OtpRedisService otpRedisService;
//
//	public UserController(WebClient.Builder webClientBuilder, OtpRedisService otpRedisService) {
//
//		this.webClientBuilder = webClientBuilder;
//		this.otpRedisService = otpRedisService;
//	}
//
//	private static final String USER_SERVICE = "SHOPSPHERE-USER-SERVICE";
//	private static final String NOTIFICATION_SERVICE = "SHOPSPHERE-NOTIFICATION-SERVICE";
//
//	private static final String CHECK_EMAIL_PATH = "/api/v1/users/check-email";
//	private static final String SEND_OTP_PATH = "/api/v1/notifications/send-otp";
//	private static final String USER_REGISTER_PATH = "/api/v1/users/register";
//	
//
//	@PostMapping("/send-otp")
//	public ResponseEntity<?> sendOtp(@Valid @RequestBody UserRegisterRequest request) {
//
//		log.info("========== SEND OTP REQUEST START ==========");
//		log.info("Registration request received for email: {}", request.getEmail());
//
//		try {
//
//			// ---------- Check Email ----------
//			String userServiceUrl = "http://" + USER_SERVICE + CHECK_EMAIL_PATH + "?email=" + request.getEmail();
//
//			Boolean exists = webClientBuilder.build().get().uri(userServiceUrl).retrieve().bodyToMono(Boolean.class)
//					.block();
//
//			if (Boolean.TRUE.equals(exists)) {
//
//				return ResponseEntity.badRequest().body("Email already registered");
//			}
//
//			// ---------- Generate OTP ----------
//			String otp = generateOtp();
//			System.out.println("OTP IS " + otp);
//
//			// ---------- Store OTP in Redis ----------
//			otpRedisService.saveOtp(request.getEmail(), otp);
//
//			log.info("OTP stored in Redis for email {}", request.getEmail());
//
//			// ---------- Call Notification Service ----------
//			String notificationUrl = "http://" + NOTIFICATION_SERVICE + SEND_OTP_PATH;
//
//			EmailRequest emailRequest = new EmailRequest();
//
//			emailRequest.setEmail(request.getEmail());
//			emailRequest.setOtp(otp);
//
//			String response = webClientBuilder.build().post().uri(notificationUrl).bodyValue(emailRequest).retrieve()
//					.bodyToMono(String.class).block();
//
//			log.info("Notification Response : {}", response);
//
//			return ResponseEntity.ok(response);
//
//		} catch (Exception e) {
//
//			log.error("SEND OTP FAILED", e);
//
//			return ResponseEntity.internalServerError().body("Failed to send OTP");
//		}
//	}
//
//	@PostMapping("/verify-otp")
//	public ResponseEntity<?> verifyOtp(@RequestBody VerifyOtpRequest request) {
//
//		try {
//
//			log.info("OTP verification request received for email: {}", request.getEmail());
//
//			boolean verified = otpRedisService.verifyOtp(request.getEmail(), request.getOtp());
//
//			if (!verified) {
//
//				log.warn("Invalid OTP for email: {}", request.getEmail());
//
//				return ResponseEntity.badRequest().body("Invalid OTP");
//			}
//
//			log.info("OTP verified successfully for email: {}", request.getEmail());
//
//			return ResponseEntity.ok("OTP verified successfully");
//
//		} catch (Exception e) {
//
//			log.error("OTP verification failed for email: {}", request.getEmail(), e);
//
//			return ResponseEntity.internalServerError().body("OTP verification failed");
//		}
//	}
//	@PostMapping("/register")
//	public ResponseEntity<?> register(
//	        @Valid @RequestBody UserRegisterRequest request) {
//
//	    log.info("User registration request received for email: {}",
//	            request.getEmail());
//
//	    try {
//
//	        String response =
//	                webClientBuilder.build()
//	                        .post()
//	                        .uri(
//	                            "http://" + USER_SERVICE +
//	                            USER_REGISTER_PATH
//	                        )
//	                        .bodyValue(request)
//	                        .retrieve()
//	                        .bodyToMono(String.class)
//	                        .block();
//
//
//	        log.info("User registration completed for email: {}",
//	                request.getEmail());
//
//
//	        return ResponseEntity.ok(response);
//
//
//	    } catch(Exception e) {
//
//	        log.error("User registration failed for email: {}",
//	                request.getEmail(), e);
//
//
//	        return ResponseEntity
//	                .internalServerError()
//	                .body("Registration failed");
//	    }
//	}
//
//	private String generateOtp() {
//
//		return String.valueOf(100000 + new java.util.Random().nextInt(900000));
//	}
//
//}

//package com.shopsphere_auth_service.controller;
//
//import java.time.Duration;
//import java.util.Map;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.http.HttpHeaders;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.MediaType;
//import org.springframework.http.ResponseCookie;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//import org.springframework.web.reactive.function.client.WebClient;
//import org.springframework.web.reactive.function.client.WebClient.Builder;
//import org.springframework.web.reactive.function.client.WebClientResponseException;
//import org.springframework.web.server.ResponseStatusException;
//
//import com.shopsphere_auth_service.config.JwtService;
//import com.shopsphere_auth_service.service.OtpRedisService;
//import com.shopsphere_common_dtos.userservice.LoginRequest;
//import com.shopsphere_common_dtos.userservice.SendOtpRequest;
//import com.shopsphere_common_dtos.userservice.UserRegisterRequest;
//import com.shopsphere_common_dtos.userservice.UserResponse;
//import com.shopsphere_common_dtos.userservice.VerifyOtpRequest;
//import com.shopsphere_common_dtos.userservice.VerifyOtpResponse;
//
//import jakarta.validation.Valid;
//
//@RestController
//@RequestMapping("/api/v1/auth")
//public class UserController {
//
//	private static final Logger log = LoggerFactory.getLogger(UserController.class);
//
//	private final OtpRedisService otpRedisService;
//	private final JwtService jwtService;
//	private final WebClient.Builder webClientBuilder;
//
//	public UserController(OtpRedisService otpRedisService, JwtService jwtService, Builder webClientBuilder) {
//		super();
//		this.otpRedisService = otpRedisService;
//		this.jwtService = jwtService;
//		this.webClientBuilder = webClientBuilder;
//	}
//
//	// 1. Send OTP
//	@PostMapping("/send-otp")
//	public ResponseEntity<?> sendOtp(@Valid @RequestBody SendOtpRequest request) {
//
//		try {
//
//			log.info("Received send OTP request for email: {}", request.getEmail());
//
//			log.info("Calling User Service to check email existence: {}", request.getEmail());
//
//			Boolean emailExists = webClientBuilder.build().get()
//					.uri("http://SHOPSPHERE-USER-SERVICE/api/v1/users/check-email?email={email}", request.getEmail())
//					.retrieve().bodyToMono(Boolean.class).block();
//
//			log.info("User Service response for email check. Email: {}, Exists: {}", request.getEmail(), emailExists);
//
//			if (Boolean.TRUE.equals(emailExists)) {
//				log.warn("Email already registered. OTP generation stopped for email: {}", request.getEmail());
//
//				String message = "Email " + request.getEmail() + " is already registered";
//
//				log.warn("Returning response: [{}]", message);
//
//				return ResponseEntity.status(HttpStatus.CONFLICT).body(message);
//			}
//
//			log.info("Email is available. Generating OTP for: {}", request.getEmail());
//
//			otpRedisService.saveGeneratedOtp(request.getEmail());
//
//			log.info("OTP generated and saved successfully for email: {}", request.getEmail());
//
//			return ResponseEntity.ok("OTP sent successfully to " + request.getEmail());
//
//		} catch (WebClientResponseException ex) {
//
//			log.error("User Service call failed. Status: {}, Response: {}", ex.getStatusCode(),
//					ex.getResponseBodyAsString());
//
//			return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.APPLICATION_JSON)
//					.body(ex.getResponseBodyAsString());
//		}
//	}
//
//	// 2. Verify OTP
//	@PostMapping("/verify-otp")
//	public ResponseEntity<?> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
//
//		try {
//
//			log.info("Received OTP verification request for email: {}", request.getEmail());
//
//			VerifyOtpResponse response = otpRedisService.verifyOtp(request);
//
//			log.info("OTP verification successful for email: {}", request.getEmail());
//
//			return ResponseEntity.ok(response);
//
//		} catch (ResponseStatusException ex) {
//
//			log.warn("OTP verification failed for email: {}. Reason: {}", request.getEmail(), ex.getReason());
//
//			return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.APPLICATION_JSON)
//					.body(Map.of("status", ex.getStatusCode().value(), "error",
//							((HttpStatus) ex.getStatusCode()).getReasonPhrase(), "message", ex.getReason()));
//
//		} catch (Exception ex) {
//
//			log.error("Unexpected error during OTP verification for email: {}", request.getEmail(), ex);
//
//			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//					.body(Map.of("status", 500, "error", "Internal Server Error", "message", "Something went wrong"));
//		}
//
//	}
//
//	// 3. Register User
//	@PostMapping("/register")
//	public ResponseEntity<?> registerUser(@Valid @RequestBody UserRegisterRequest request) {
//
//		try {
//
//			log.info("Registration request received for email: {}", request.getEmail());
//
//			// Validate verification token from Redis
//			boolean isTokenValid = otpRedisService.verifyRegistrationToken(request);
//
//			if (!isTokenValid) {
//
//				return ResponseEntity.status(HttpStatus.FORBIDDEN)
//						.body("Email verification required before registration");
//			}
//
//			// Call User Service using WebClient
//			String response = webClientBuilder.build().post()
//					.uri("http://SHOPSPHERE-USER-SERVICE/api/v1/users/register").bodyValue(request).retrieve()
//					.bodyToMono(String.class).block();
//
//			return ResponseEntity.status(HttpStatus.CREATED).body(response);
//
//		} catch (WebClientResponseException ex) {
//
//			return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.APPLICATION_JSON)
//					.body(ex.getResponseBodyAsString());
//		}
//	}
//
//	// 4. Login User
//	@PostMapping("/login")
//	public ResponseEntity<?> loginUser(@Valid @RequestBody LoginRequest request) {
//
//		log.info("Login request received for email: {}", request.getEmail());
//
//		try {
//
//			log.info("Validating user credentials through User Service. email={}", request.getEmail());
//
//			UserResponse userResponse = webClientBuilder.build().post()
//					.uri("http://SHOPSPHERE-USER-SERVICE/api/v1/users/login").bodyValue(request).retrieve()
//					.bodyToMono(UserResponse.class).block();
//
//			if (userResponse == null) {
//
//				log.warn("User Service returned empty response. email={}", request.getEmail());
//
//				return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid username or password");
//			}
//
//			log.info("User authentication successful. userId={}, email={}, role={}", userResponse.getId(),
//					userResponse.getEmail(), userResponse.getRole());
//
//			// Generate JWT
//			String token = jwtService.generateToken(userResponse.getId(), userResponse.getEmail(),
//					userResponse.getRole());
//
//			log.info("JWT generated successfully. userId={}", userResponse.getId());
//
//			// Store JWT in HttpOnly cookie
//			ResponseCookie cookie = ResponseCookie.from("token", token).httpOnly(true).secure(false) // true in
//																										// production
//																										// with HTTPS
//					.path("/").maxAge(Duration.ofHours(24)).build();
//
//			log.info("JWT stored in HttpOnly cookie. userId={}, expiration=24h", userResponse.getId());
//
//			// Do not return JWT in JSON
//			UserResponse response = new UserResponse(null, userResponse.getId(), userResponse.getEmail(),
//					userResponse.getRole());
//
//			log.info("Login completed successfully. userId={}", userResponse.getId());
//
//			return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body(response);
//
//		} catch (WebClientResponseException ex) {
//
//			log.warn("Login failed. email={}, status={}", request.getEmail(), ex.getStatusCode());
//
//			log.debug("User Service error response: {}", ex.getResponseBodyAsString());
//
//			return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.APPLICATION_JSON)
//					.body(ex.getResponseBodyAsString());
//
//		} catch (Exception ex) {
//
//			log.error("Unexpected error during login. email={}", request.getEmail(), ex);
//
//			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//					.body("Login failed due to an internal server error");
//		}
//	}
//}
=======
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
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc
