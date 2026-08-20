package com.shopsphere_admin_service.controller;

import com.shopsphere_common_dtos.product_service.CreateProductRequest;
import com.shopsphere_common_dtos.product_service.ProductResponse;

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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/admin/products")
public class AdminProductController {

	private static final Logger log = LoggerFactory.getLogger(AdminProductController.class);

	private final WebClient.Builder webClientBuilder;

	private static final String API_GATEWAY_SERVICE_NAME = "shopsphere-product-service";
	private static final String PRODUCT_PATH_ON_GATEWAY = "/api/v1/products";

	public AdminProductController(WebClient.Builder webClientBuilder) {
		this.webClientBuilder = webClientBuilder;
	}

	// ============================================================
	// CREATE PRODUCT
	// ============================================================

	@PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public Mono<ResponseEntity<ProductResponse>> createProduct(

			@CookieValue(name = "accessToken", required = false) String accessToken,

			@RequestPart("request") CreateProductRequest request,

			@RequestPart("images") List<FilePart> images) {

		log.info("========================================");
		log.info("ADMIN SERVICE - CREATE PRODUCT API HIT");

		// --------------------------------------------------------
		// Check access token
		// --------------------------------------------------------

		if (accessToken == null || accessToken.isBlank()) {

			log.warn("Access token cookie is missing");

			return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
		}

		log.info("Access token received from browser cookie");

		log.info("Create product request received. name={}, price={}, stockQuantity={}, categoryId={}",
				request.getName(), request.getPrice(), request.getStockQuantity(), request.getCategory());

		log.info("Product images received. count={}", images != null ? images.size() : 0);

		// --------------------------------------------------------
		// Build Gateway URL
		// --------------------------------------------------------

		String productServiceUrl = "http://" + API_GATEWAY_SERVICE_NAME + PRODUCT_PATH_ON_GATEWAY;

		log.info("Forwarding CREATE PRODUCT request to: {}", productServiceUrl);

		// --------------------------------------------------------
		// Build multipart request
		// --------------------------------------------------------

		MultipartBodyBuilder bodyBuilder = new MultipartBodyBuilder();

		// Product JSON
		bodyBuilder.part("request", request).contentType(MediaType.APPLICATION_JSON);

		// --------------------------------------------------------
		// Add all images
		// --------------------------------------------------------

		if (images != null) {

			for (FilePart image : images) {

				log.info("Forwarding image. filename={}", image.filename());

				bodyBuilder.asyncPart("images", image.content(), DataBuffer.class).filename(image.filename())
						.contentType(image.headers().getContentType() != null ? image.headers().getContentType()
								: MediaType.APPLICATION_OCTET_STREAM);
			}
		}

		// --------------------------------------------------------
		// Forward request to Product Service
		// --------------------------------------------------------

		return webClientBuilder.build().post().uri(productServiceUrl)

				.header(HttpHeaders.COOKIE, "accessToken=" + accessToken)

				.contentType(MediaType.MULTIPART_FORM_DATA)

				.body(BodyInserters.fromMultipartData(bodyBuilder.build()))

				.retrieve()

				.toEntity(ProductResponse.class)

				.doOnSuccess(response -> {

					log.info("Product service response received. status={}", response.getStatusCode());

					log.info("ADMIN SERVICE - CREATE PRODUCT API COMPLETED");
				})

				.doOnError(error -> {

					log.error("Failed to forward create product request", error);
				})

				.onErrorResume(error -> {

					log.error("Returning error response from Admin Service", error);

					return Mono.just(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
				});
	}
}