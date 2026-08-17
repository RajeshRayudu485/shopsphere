package com.shopsphere_admin_service.controller;

import com.shopsphere_common_dtos.product_service.CreateProductRequest;
import com.shopsphere_common_dtos.product_service.ProductResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/admin/products")
public class AdminProductController {

	private static final Logger log = LoggerFactory.getLogger(AdminProductController.class);

	private final WebClient.Builder webClientBuilder;

	private static final String API_GATEWAY_SERVICE_NAME = "shopsphere-api-gateway-service";

	private static final String PRODUCT_PATH_ON_GATEWAY = "/api/v1/products";

	public AdminProductController(WebClient.Builder webClientBuilder) {
		this.webClientBuilder = webClientBuilder;
	}

	// ============================================================
	// CREATE PRODUCT
	// ============================================================

	@PostMapping
	public Mono<ResponseEntity<ProductResponse>> createProduct(
			@CookieValue(name = "accessToken", required = false) String accessToken,

			@RequestBody CreateProductRequest request) {

		log.info("========================================");
		log.info("ADMIN SERVICE - CREATE PRODUCT API HIT");

		// --------------------------------------------------------
		// Check access token cookie
		// --------------------------------------------------------

		if (accessToken == null || accessToken.isBlank()) {

			log.warn("Access token cookie is missing");

			return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
		}

		log.info("Access token received from browser cookie");

		log.info("Create product request received. name={}, price={}, stockQuantity={}, categoryId={}",
				request.getName(), request.getPrice(), request.getStockQuantity(), request.getCategoryId());

		// --------------------------------------------------------
		// Forward request to API Gateway
		// --------------------------------------------------------

		log.info("Forwarding CREATE PRODUCT request to API Gateway");

		return webClientBuilder.build().post().uri("http://localhost:8080/api/v1/admin/products")
				.header(HttpHeaders.COOKIE, "accessToken=" + accessToken).bodyValue(request).retrieve()
				.toEntity(ProductResponse.class)

				.doOnSuccess(response -> {

					log.info("Product service response received. status={}", response.getStatusCode());

					log.info("ADMIN SERVICE - CREATE PRODUCT API COMPLETED");
				})

				.doOnError(error -> {

					log.error("Failed to forward create product request to API Gateway", error);
				})

				.onErrorResume(error -> {

					log.error("Returning error response from Admin Service", error);

					return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
				});
	}
}