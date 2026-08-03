package com.shopsphere_auth_service.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

import com.shopsphere_auth_service.service.OtpRedisService;
import com.shopsphere_common_dtos.userservice.EmailRequest;
import com.shopsphere_common_dtos.userservice.UserRegisterRequest;
import com.shopsphere_common_dtos.userservice.VerifyOtpRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/auth")
public class UserController {

	private static final Logger log = LoggerFactory.getLogger(UserController.class);

	private final WebClient.Builder webClientBuilder;

	private final OtpRedisService otpRedisService;

	public UserController(WebClient.Builder webClientBuilder, OtpRedisService otpRedisService) {

		this.webClientBuilder = webClientBuilder;
		this.otpRedisService = otpRedisService;
	}

	private static final String USER_SERVICE = "SHOPSPHERE-USER-SERVICE";
	private static final String NOTIFICATION_SERVICE = "SHOPSPHERE-NOTIFICATION-SERVICE";

	private static final String CHECK_EMAIL_PATH = "/api/v1/users/check-email";
	private static final String SEND_OTP_PATH = "/api/v1/notifications/send-otp";
	private static final String USER_REGISTER_PATH = "/api/v1/users/register";
	

	@PostMapping("/send-otp")
	public ResponseEntity<?> sendOtp(@Valid @RequestBody UserRegisterRequest request) {

		log.info("========== SEND OTP REQUEST START ==========");
		log.info("Registration request received for email: {}", request.getEmail());

		try {

			// ---------- Check Email ----------
			String userServiceUrl = "http://" + USER_SERVICE + CHECK_EMAIL_PATH + "?email=" + request.getEmail();

			Boolean exists = webClientBuilder.build().get().uri(userServiceUrl).retrieve().bodyToMono(Boolean.class)
					.block();

			if (Boolean.TRUE.equals(exists)) {

				return ResponseEntity.badRequest().body("Email already registered");
			}

			// ---------- Generate OTP ----------
			String otp = generateOtp();
			System.out.println("OTP IS " + otp);

			// ---------- Store OTP in Redis ----------
			otpRedisService.saveOtp(request.getEmail(), otp);

			log.info("OTP stored in Redis for email {}", request.getEmail());

			// ---------- Call Notification Service ----------
			String notificationUrl = "http://" + NOTIFICATION_SERVICE + SEND_OTP_PATH;

			EmailRequest emailRequest = new EmailRequest();

			emailRequest.setEmail(request.getEmail());
			emailRequest.setOtp(otp);

			String response = webClientBuilder.build().post().uri(notificationUrl).bodyValue(emailRequest).retrieve()
					.bodyToMono(String.class).block();

			log.info("Notification Response : {}", response);

			return ResponseEntity.ok(response);

		} catch (Exception e) {

			log.error("SEND OTP FAILED", e);

			return ResponseEntity.internalServerError().body("Failed to send OTP");
		}
	}

	@PostMapping("/verify-otp")
	public ResponseEntity<?> verifyOtp(@RequestBody VerifyOtpRequest request) {

		try {

			log.info("OTP verification request received for email: {}", request.getEmail());

			boolean verified = otpRedisService.verifyOtp(request.getEmail(), request.getOtp());

			if (!verified) {

				log.warn("Invalid OTP for email: {}", request.getEmail());

				return ResponseEntity.badRequest().body("Invalid OTP");
			}

			log.info("OTP verified successfully for email: {}", request.getEmail());

			return ResponseEntity.ok("OTP verified successfully");

		} catch (Exception e) {

			log.error("OTP verification failed for email: {}", request.getEmail(), e);

			return ResponseEntity.internalServerError().body("OTP verification failed");
		}
	}
	@PostMapping("/register")
	public ResponseEntity<?> register(
	        @Valid @RequestBody UserRegisterRequest request) {

	    log.info("User registration request received for email: {}",
	            request.getEmail());

	    try {

	        String response =
	                webClientBuilder.build()
	                        .post()
	                        .uri(
	                            "http://" + USER_SERVICE +
	                            USER_REGISTER_PATH
	                        )
	                        .bodyValue(request)
	                        .retrieve()
	                        .bodyToMono(String.class)
	                        .block();


	        log.info("User registration completed for email: {}",
	                request.getEmail());


	        return ResponseEntity.ok(response);


	    } catch(Exception e) {

	        log.error("User registration failed for email: {}",
	                request.getEmail(), e);


	        return ResponseEntity
	                .internalServerError()
	                .body("Registration failed");
	    }
	}

	private String generateOtp() {

		return String.valueOf(100000 + new java.util.Random().nextInt(900000));
	}

}