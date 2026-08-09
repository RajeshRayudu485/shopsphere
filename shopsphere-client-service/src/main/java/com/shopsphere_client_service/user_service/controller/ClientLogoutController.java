package com.shopsphere_client_service.user_service.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.reactive.function.client.WebClient;

@RestController
@RequestMapping("/api/v1/client")
public class ClientLogoutController {

	private static final Logger logger = LoggerFactory.getLogger(ClientLogoutController.class);

	private final WebClient.Builder webClientBuilder;

	public ClientLogoutController(WebClient.Builder webClientBuilder) {
		this.webClientBuilder = webClientBuilder;
	}

	@PostMapping("/logout")
	public ResponseEntity<?> logout() {

		logger.info("Logout request received from client");

		try {

			logger.info("Calling Auth Service logout");

			ResponseEntity<String> response = webClientBuilder.build().post()
					.uri("http://SHOPSPHERE-AUTH-SERVICE/api/v1/auth/logout").retrieve().toEntity(String.class).block();

			if (response == null) {

				logger.warn("Auth Service returned null response");

				return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Logout failed");
			}

			logger.info("Auth Service logout response received. status={}", response.getStatusCode());

			ResponseEntity.BodyBuilder responseBuilder = ResponseEntity.status(response.getStatusCode());

			// IMPORTANT:
			// Forward Set-Cookie from Auth Service to browser
			String setCookie = response.getHeaders().getFirst(HttpHeaders.SET_COOKIE);

			if (setCookie != null) {

				logger.info("Forwarding Set-Cookie header to client");

				responseBuilder.header(HttpHeaders.SET_COOKIE, setCookie);
			} else {

				logger.warn("Auth Service did not return Set-Cookie header");
			}

			return responseBuilder.body(response.getBody());

		} catch (Exception ex) {

			logger.error("Unexpected error during logout", ex);

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body("Logout failed due to an internal server error");
		}
	}
}
