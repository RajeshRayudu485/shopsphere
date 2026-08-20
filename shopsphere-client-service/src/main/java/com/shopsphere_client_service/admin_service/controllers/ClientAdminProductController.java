package com.shopsphere_client_service.admin_service.controllers;

import java.math.BigDecimal;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import com.shopsphere_common_dtos.product_service.ProductResponse;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/client/admin/products")
public class ClientAdminProductController {

	private static final Logger log = LoggerFactory.getLogger(ClientAdminProductController.class);

	private final WebClient.Builder webClientBuilder;

	private static final String API_GATEWAY_SERVICE_NAME = "shopsphere-api-gateway-service";

	private static final String PRODUCT_PATH_ON_GATEWAY = "/api/v1/admin/products";

	public ClientAdminProductController(WebClient.Builder webClientBuilder) {

		this.webClientBuilder = webClientBuilder;
	}

	// ============================================================
	// CREATE PRODUCT
	// ============================================================

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public Mono<ResponseEntity<ProductResponse>> createProduct(

			@CookieValue(name = "accessToken", required = false) String accessToken,

			@RequestPart("request.name") String name,

			@RequestPart("request.description") String description,

			@RequestPart("request.price") BigDecimal price,

			@RequestPart("request.stockQuantity") Integer stockQuantity,

			@RequestPart("request.active") Boolean active,

			@RequestPart("request.category.name") String categoryName,

			@RequestPart("request.category.description") String categoryDescription,

			@RequestPart("images") List<FilePart> images) {

		log.info("========================================");
		log.info("CLIENT ADMIN CREATE PRODUCT API HIT");

		// ========================================================
		// CHECK ACCESS TOKEN
		// ========================================================

		if (accessToken == null || accessToken.isBlank()) {

			log.warn("Access token cookie is missing");

			return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
		}

		log.info("Access token received");

		// ========================================================
		// LOG REQUEST
		// ========================================================

		log.info("Product request: name={}, price={}, stockQuantity={}", name, price, stockQuantity);

		log.info("Category: name={}, description={}", categoryName, categoryDescription);

		log.info("Images received. count={}", images != null ? images.size() : 0);

		// ========================================================
		// BUILD MULTIPART REQUEST
		// ========================================================

		MultipartBodyBuilder builder = new MultipartBodyBuilder();

		// ========================================================
		// PRODUCT FIELDS
		// ========================================================

		builder.part("request.name", name);

		builder.part("request.description", description);

		builder.part("request.price", price.toString());

		builder.part("request.stockQuantity", stockQuantity.toString());

		builder.part("request.active", active.toString());

		// ========================================================
		// CATEGORY FIELDS
		// ========================================================

		builder.part("request.category.name", categoryName);

		builder.part("request.category.description", categoryDescription);

		// ========================================================
		// IMAGES
		// ========================================================

		if (images != null) {

			for (FilePart image : images) {

				if (image == null || image.filename() == null) {
					continue;
				}

				log.info("Forwarding image: {}", image.filename());

				MediaType imageContentType = image.headers().getContentType();

				if (imageContentType == null) {

					imageContentType = MediaType.APPLICATION_OCTET_STREAM;
				}

				builder.asyncPart("images", image.content(), DataBuffer.class).filename(image.filename())
						.contentType(imageContentType);
			}
		}

		// ========================================================
		// GATEWAY URL
		// ========================================================

		String productServiceUrl = "lb://" + API_GATEWAY_SERVICE_NAME + PRODUCT_PATH_ON_GATEWAY;

		log.info("Forwarding CREATE PRODUCT request to: {}", productServiceUrl);

		// ========================================================
		// FORWARD REQUEST
		// ========================================================

		return webClientBuilder.build().post().uri(productServiceUrl)

				.header(HttpHeaders.COOKIE, "accessToken=" + accessToken)

				// DO NOT manually set:
				// Content-Type: multipart/form-data
				//
				// WebClient generates the boundary.
				.body(BodyInserters.fromMultipartData(builder.build()))

				.retrieve()

				.toEntity(ProductResponse.class)

				// =================================================
				// SUCCESS
				// =================================================

				.doOnSuccess(response -> {

					log.info("Product created successfully. status={}", response.getStatusCode());

					log.info("CLIENT ADMIN CREATE PRODUCT API COMPLETED");
				})

				// =================================================
				// ERROR
				// =================================================

				.doOnError(error -> {

					log.error("Failed to create product", error);
				})

				.onErrorResume(error -> {

					log.error("Returning error response from Client Service", error);

					return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
				});
	}
}