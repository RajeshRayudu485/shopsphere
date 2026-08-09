package com.shopsphere_client_service.user_service.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClient.Builder;

import com.shopsphere_client_service.config.CookieTokenExtractor;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/client")
public class ClientProfileController {

	private static final Logger log = LoggerFactory.getLogger(ClientProfileController.class);

	private final WebClient.Builder webClientBuilder;
	private final CookieTokenExtractor cookieTokenExtractor;

	private static final String API_GATEWAY_SERVICE_NAME = "shopsphere-api-gateway-service";

	private static final String USER_PROFILE_PATH_ON_GATEWAY = "/api/v1/users/profile";

	public ClientProfileController(Builder webClientBuilder, CookieTokenExtractor cookieTokenExtractor) {
		this.webClientBuilder = webClientBuilder;
		this.cookieTokenExtractor = cookieTokenExtractor;
	}

	@GetMapping("/user-profile")
	public Mono<ResponseEntity<String>> getUserProfile(
			@RequestHeader(value = HttpHeaders.COOKIE, required = false) String cookie) {

		String token = cookieTokenExtractor.extractTokenFromCookie(cookie);

		if (token == null || token.isEmpty()) {
			log.warn("Missing Authorization token from cookie");

			return Mono.just(ResponseEntity.badRequest().body("Authorization token is missing"));
		}

		log.info("Fetching user profile through API Gateway");

		return webClientBuilder.build().get().uri("lb://" + API_GATEWAY_SERVICE_NAME + USER_PROFILE_PATH_ON_GATEWAY)
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + token).retrieve().toEntity(String.class)
				.doOnSuccess(res -> log.info("User profile fetched with status: {}", res.getStatusCode()))
				.doOnError(e -> log.error("Failed to fetch user profile", e))
				.onErrorMap(e -> new RuntimeException("Error fetching user profile", e));
	}
}
