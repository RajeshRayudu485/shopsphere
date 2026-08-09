//package com.shopsphere_client_service.controller;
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
//import com.shopsphere_common_dtos.userservice.UserRegisterRequest;
//import com.shopsphere_common_dtos.userservice.VerifyOtpRequest;
//
//import jakarta.validation.Valid;
//
//@RestController
//@RequestMapping("/api/v1/client")
//public class UserRegisterController {
//
//	private static final Logger log = LoggerFactory.getLogger(UserRegisterController.class);
//
//	private final WebClient.Builder webClientBuilder;
//
//	public UserRegisterController(WebClient.Builder webClientBuilder) {
//		this.webClientBuilder = webClientBuilder;
//	}
//
//	private static final String API_GATEWAY_SERVICE_NAME = "SHOPSPHERE-API-GATEWAY-SERVICE";
//
//	private static final String USER_SENDING_OTP_PATH = "/api/v1/auth/send-otp";
//	
//	private static final String USER_EMAIL_VERIFY_PATH = "/api/v1/auth/verify-otp"; 
//	
//	private static final String USER_REGISTER_PATH = "/api/v1/auth/register";
//	@PostMapping("/send-otp")
//	public ResponseEntity<?> sendOtp(@Valid @RequestBody UserRegisterRequest request) {
//
//	    log.info("User registration request received for email: {}", request.getEmail());
//
//	    try {
//
//	        String response = webClientBuilder.build()
//	                .post()
//	                .uri("lb://" + API_GATEWAY_SERVICE_NAME + USER_SENDING_OTP_PATH)
//	                .bodyValue(request)
//	                .retrieve()
//	                .bodyToMono(String.class)
//	                .block();
//
//	        log.info("OTP request successful for email: {}", request.getEmail());
//
//	        return ResponseEntity.ok(response);
//
//	    } catch (Exception e) {
//
//	        log.error("User registration failed for email: {}", request.getEmail(), e);
//
//	        return ResponseEntity.internalServerError()
//	                .body("Registration failed: " + e.getMessage());
//	    }
//	}
//	@PostMapping("/verify-otp")
//	public ResponseEntity<?> verifyOtp(
//	        @Valid @RequestBody VerifyOtpRequest request) {
//
//	    log.info("OTP verification request for {}", request.getEmail());
//
//	    try {
//
//	        String response = webClientBuilder.build()
//	                .post()
//	                .uri("lb://" + API_GATEWAY_SERVICE_NAME 
//	                        + USER_EMAIL_VERIFY_PATH)
//	                .bodyValue(request)
//	                .retrieve()
//	                .bodyToMono(String.class)
//	                .block();
//
//	        return ResponseEntity.ok(response);
//
//	    } catch (Exception e) {
//
//	        log.error("OTP verification failed", e);
//
//	        return ResponseEntity
//	                .internalServerError()
//	                .body(e.getMessage());
//	    }
//	    
//	}
//	@PostMapping("/register")
//	public ResponseEntity<?> register(
//	        @Valid @RequestBody UserRegisterRequest request) {
//
//
//	    log.info("User registration request for email: {}",
//	            request.getEmail());
//
//
//	    try {
//
//	        String response =
//	                webClientBuilder.build()
//	                        .post()
//	                        .uri("lb://" 
//	                             + API_GATEWAY_SERVICE_NAME
//	                             + USER_REGISTER_PATH)
//	                        .bodyValue(request)
//	                        .retrieve()
//	                        .bodyToMono(String.class)
//	                        .block();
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
//	        return ResponseEntity
//	                .internalServerError()
//	                .body("Registration failed");
//	    }
//	}
//}