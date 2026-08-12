package com.shopsphere_client_service.user_service.controllers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import com.shopsphere_common_dtos.userservice.SendOtpRequest;
import com.shopsphere_common_dtos.userservice.UserRegisterRequest;
import com.shopsphere_common_dtos.userservice.VerifyOtpRequest;
import com.shopsphere_common_dtos.userservice.VerifyOtpResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/client")
public class ClientRegisterController {

	private static final Logger log = LoggerFactory.getLogger(ClientRegisterController.class);

	private final WebClient.Builder webClientBuilder;

	public ClientRegisterController(WebClient.Builder webClientBuilder) {

		this.webClientBuilder = webClientBuilder;
	}

	// 1. Send OTP
	@PostMapping("/send-otp")
	public ResponseEntity<?> sendOtp(@Valid @RequestBody SendOtpRequest request) {

		try {

			log.info("Client Service: Requesting OTP for email: {}", request.getEmail());

			String response = webClientBuilder.build().post()
					.uri("http://SHOPSPHERE-API-GATEWAY-SERVICE/api/v1/auth/send-otp").bodyValue(request).retrieve()
					.bodyToMono(String.class).block();

			return ResponseEntity.ok(response);

		} catch (WebClientResponseException ex) {

			return handleWebClientException(ex);
		}

	}

	// 2. Verify OTP
	@PostMapping("/verify-otp")
	public ResponseEntity<?> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {

		try {

			log.info("Client Service: Verifying OTP for email: {}", request.getEmail());

			VerifyOtpResponse response = webClientBuilder.build().post()
					.uri("http://SHOPSPHERE-API-GATEWAY-SERVICE/api/v1/auth/verify-otp").bodyValue(request).retrieve()
					.bodyToMono(VerifyOtpResponse.class).block();

			return ResponseEntity.ok(response);

		} catch (WebClientResponseException ex) {

			return handleWebClientException(ex);
		}
	}

	// 3. Register User
	@PostMapping("/register")
	public ResponseEntity<?> register(@Valid @RequestBody UserRegisterRequest request) {

		try {

			log.info("Client Service: Registering user for email: {}", request.getEmail());

			String response = webClientBuilder.build().post()
					.uri("http://SHOPSPHERE-API-GATEWAY-SERVICE/api/v1/auth/register").bodyValue(request).retrieve()
					.bodyToMono(String.class).block();

			return ResponseEntity.status(HttpStatus.CREATED).body(response);

		} catch (WebClientResponseException ex) {

			return handleWebClientException(ex);
		}
	}

	private ResponseEntity<?> handleWebClientException(WebClientResponseException ex) {

		String body = ex.getResponseBodyAsString();

		log.error("Client received from Gateway: [{}]", body);

		return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.TEXT_PLAIN).body(body);
	}
}