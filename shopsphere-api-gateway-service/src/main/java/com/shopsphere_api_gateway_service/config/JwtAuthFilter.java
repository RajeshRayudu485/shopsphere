package com.shopsphere_api_gateway_service.config;

import java.nio.charset.StandardCharsets;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import io.jsonwebtoken.Claims;
import reactor.core.publisher.Mono;

@Component
public class JwtAuthFilter implements GlobalFilter, Ordered {

	private static final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);

	private final JwtService jwtService;

	public JwtAuthFilter(JwtService jwtService) {
		this.jwtService = jwtService;
	}

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

		String path = exchange.getRequest().getURI().getPath();

		log.info("JWT filter request. path={}", path);

		// ============================================================
		// 1. PUBLIC AUTH APIs
		// ============================================================

		if (path.startsWith("/api/v1/auth/")) {
			log.info("Public auth path - skipping JWT validation");
			return chain.filter(exchange);
		}

		// ============================================================
		// 2. GET ACCESS TOKEN FROM COOKIE
		// ============================================================

		String token = null;

		List<String> cookies = exchange.getRequest().getHeaders().get(HttpHeaders.COOKIE);

		if (cookies != null) {

			for (String cookieHeader : cookies) {

				String[] cookiePairs = cookieHeader.split(";");

				for (String cookiePair : cookiePairs) {

					String[] cookie = cookiePair.trim().split("=", 2);

					if (cookie.length == 2 && "accessToken".equals(cookie[0])) {

						token = cookie[1];
						break;
					}
				}

				if (token != null) {
					break;
				}
			}
		}

		// ============================================================
		// 3. TOKEN NOT FOUND
		// ============================================================

		if (token == null || token.isBlank()) {

			log.warn("Access token cookie not found");

			return unauthorized(exchange, "Access token missing");
		}

		log.debug("Access token found in cookie");

		// ============================================================
		// 4. VALIDATE JWT
		// ============================================================

		try {

			if (!jwtService.validateToken(token)) {

				log.warn("Access token is invalid");

				return unauthorized(exchange, "Invalid JWT token");
			}

			log.debug("Access token is valid");

			// ========================================================
			// 5. EXTRACT CLAIMS
			// ========================================================

			Claims claims = jwtService.extractAllClaims(token);

			String role = claims.get("role", String.class);

			Long userId = claims.get("userId", Long.class);

			String email = claims.get("email", String.class);

			log.info("JWT claims extracted. userId={}, email={}, role={}", userId, email, role);

			// ========================================================
			// 6. CHECK REQUIRED CLAIMS
			// ========================================================

			if (role == null || userId == null) {

				log.warn("JWT missing required userId or role claim");

				return unauthorized(exchange, "Missing role or userId in token");
			}

			// ========================================================
			// 7. ROLE AUTHORIZATION
			// ========================================================

			if ("USER".equals(role) && !path.startsWith("/api/v1/users/")) {

				log.warn("USER role denied access to path={}", path);

				return unauthorized(exchange, "Access Denied: USER role not allowed");
			}

			if ("MERCHANT".equals(role) && !path.startsWith("/api/v1/merchant/")) {

				log.warn("MERCHANT role denied access to path={}", path);

				return unauthorized(exchange, "Access Denied: MERCHANT role not allowed");
			}

			if ("ADMIN".equals(role) && !path.startsWith("/api/v1/admin/")) {

				log.warn("ADMIN role denied access to path={}", path);

				return unauthorized(exchange, "Access Denied: ADMIN role not allowed");
			}

			// ========================================================
			// 8. ADD USER INFORMATION TO REQUEST
			// ========================================================

			final String finalToken = token;

			ServerWebExchange mutatedExchange = exchange.mutate()
					.request(builder -> builder.header("X-User-Id", String.valueOf(userId))
							.header("X-User-Email", email != null ? email : "").header("X-User-Role", role)
							.header(HttpHeaders.AUTHORIZATION, "Bearer " + finalToken).build())
					.build();

			log.info("JWT validated successfully. userId={}, role={}", userId, role);

			return chain.filter(mutatedExchange);

		} catch (Exception ex) {

			log.error("Exception while validating JWT", ex);

			return unauthorized(exchange, "Invalid or expired JWT token");
		}
	}

	// ================================================================
	// UNAUTHORIZED RESPONSE
	// ================================================================

	private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {

		log.warn("Unauthorized request: {}", message);

		exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);

		exchange.getResponse().getHeaders().add(HttpHeaders.CONTENT_TYPE, "application/json");

		String body = String.format("{\"error\":\"%s\"}", message);

		return exchange.getResponse().writeWith(
				Mono.just(exchange.getResponse().bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8))));
	}

	@Override
	public int getOrder() {
		return -1;
	}
}