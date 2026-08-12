package com.shopsphere_client_service.admin_service.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.shopsphere_common_dtos.admin_service.AdminRegisterRequest;
import com.shopsphere_common_dtos.userservice.SendOtpRequest;
import com.shopsphere_common_dtos.userservice.VerifyOtpRequest;
import com.shopsphere_common_dtos.userservice.VerifyOtpResponse;

@RestController
@RequestMapping("/api/v1/client/admin")
public class ClientAdminRegisterController {

	private static final Logger log = LoggerFactory.getLogger(ClientAdminRegisterController.class);

	private final WebClient.Builder webClientBuilder;

	public ClientAdminRegisterController(WebClient.Builder webClientBuilder) {

		this.webClientBuilder = webClientBuilder;
	}

	// 1. Admin Send OTP
	@PostMapping("/send-otp")
	public ResponseEntity<?> sendOtp(@RequestBody SendOtpRequest request) {

		try {

			log.info("Client Service: Requesting Admin OTP for email: {}", request.getEmail());

			String response = webClientBuilder.build().post()
					.uri("http://SHOPSPHERE-API-GATEWAY-SERVICE/api/v1/auth/admin/send-otp").bodyValue(request)
					.retrieve().bodyToMono(String.class).block();

			return ResponseEntity.ok(response);

		} catch (WebClientResponseException ex) {

			return handleWebClientException(ex);
		}
	}

	// 2. Admin Verify OTP
	@PostMapping("/verify-otp")
	public ResponseEntity<?> verifyOtp(@RequestBody VerifyOtpRequest request) {

		try {

			log.info("Client Service: Verifying Admin OTP for email: {}", request.getEmail());

			VerifyOtpResponse response = webClientBuilder.build().post()
					.uri("http://SHOPSPHERE-API-GATEWAY-SERVICE/api/v1/auth/admin/verify-otp").bodyValue(request)
					.retrieve().bodyToMono(VerifyOtpResponse.class).block();

			return ResponseEntity.ok(response);

		} catch (WebClientResponseException ex) {

			return handleWebClientException(ex);
		}
	}

	// 3. Admin Registration
	@PostMapping("/register")
	public ResponseEntity<?> registerAdmin(@RequestBody AdminRegisterRequest request) {

		try {

			log.info("Client Service: Registering admin. email={}, tokenPresent={}", request.getEmail(),
					request.getVerificationToken() != null && !request.getVerificationToken().isBlank());

			String response = webClientBuilder.build().post()
					.uri("http://SHOPSPHERE-API-GATEWAY-SERVICE/api/v1/auth/admin/register").bodyValue(request)
					.retrieve().bodyToMono(String.class).block();

			return ResponseEntity.status(HttpStatus.CREATED).body(response);

		} catch (WebClientResponseException ex) {

			return handleWebClientException(ex);
		}
	}

	private ResponseEntity<?> handleWebClientException(WebClientResponseException ex) {
		// TODO Auto-generated method stub
		return null;
	}
}