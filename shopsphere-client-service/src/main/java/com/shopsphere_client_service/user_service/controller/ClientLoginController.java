package com.shopsphere_client_service.user_service.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import com.shopsphere_common_dtos.userservice.LoginRequest;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/client")
public class ClientLoginController {

	private static final Logger log = LoggerFactory.getLogger(ClientLoginController.class);

	private final WebClient webClient;

	public ClientLoginController(WebClient.Builder builder) {
		this.webClient = builder.baseUrl("http://SHOPSPHERE-API-GATEWAY-SERVICE").build();
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {

		log.info("CLIENT LOGIN API HIT");
		log.info("Login request received. Email: {}", loginRequest.getEmail());

		try {

			return webClient.post().uri("/api/v1/auth/login").bodyValue(loginRequest).retrieve().toEntity(Object.class)
					.block();

		} catch (WebClientResponseException ex) {

			return ResponseEntity.status(ex.getStatusCode()).contentType(MediaType.TEXT_PLAIN)
					.body(ex.getResponseBodyAsString());
		}
	}
}