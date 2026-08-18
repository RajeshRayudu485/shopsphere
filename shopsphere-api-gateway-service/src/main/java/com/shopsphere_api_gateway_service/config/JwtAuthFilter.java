package com.shopsphere_api_gateway_service.config;

import java.nio.charset.StandardCharsets;
import java.util.List;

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
<<<<<<< HEAD

	private final JwtService jwtService;

	public JwtAuthFilter(JwtService jwtService) {
		this.jwtService = jwtService;
	}

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {

		String path = exchange.getRequest().getURI().getPath();

		System.out.println("==========================================");
		System.out.println("JWT FILTER REQUEST");
		System.out.println("Request path: " + path);
		System.out.println("==========================================");

		// ============================================================
		// 1. PUBLIC AUTH APIs
		// ============================================================

		if (path.startsWith("/api/v1/auth/")) {

			System.out.println("Public auth path - skipping JWT validation");
			System.out.println("Path: " + path);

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

			System.out.println("Access token cookie not found");

			return unauthorized(exchange, "Access token missing");
		}

		System.out.println("Access token found in cookie");

		// ============================================================
		// 4. VALIDATE JWT
		// ============================================================

		try {

			if (!jwtService.validateToken(token)) {

				System.out.println("Access token is invalid");

				return unauthorized(exchange, "Invalid JWT token");
			}

			System.out.println("Access token is valid");

			// ========================================================
			// 5. EXTRACT CLAIMS
			// ========================================================

			Claims claims = jwtService.extractAllClaims(token);

			String role = claims.get("role", String.class);

			Long userId = claims.get("userId", Long.class);

			String email = claims.get("email", String.class);

			System.out.println("JWT Claims:");
			System.out.println("User ID : " + userId);
			System.out.println("Email   : " + email);
			System.out.println("Role    : " + role);

			// ========================================================
			// 6. CHECK REQUIRED CLAIMS
			// ========================================================

			if (role == null || userId == null) {

				System.out.println("JWT missing required userId or role claim");

				return unauthorized(exchange, "Missing role or userId in token");
			}

			// ========================================================
			// 7. ROLE AUTHORIZATION
			// ========================================================

			if ("USER".equals(role) && !path.startsWith("/api/v1/users/")) {

				System.out.println("USER role denied access to: " + path);

				return unauthorized(exchange, "Access Denied: USER role not allowed");
			}

			if ("MERCHANT".equals(role) && !path.startsWith("/merchant/")) {

				System.out.println("MERCHANT role denied access to: " + path);

				return unauthorized(exchange, "Access Denied: MERCHANT role not allowed");
			}

			if ("ADMIN".equals(role) && !path.startsWith("/api/v1/admin/")) {

				System.out.println("ADMIN role denied access to: " + path);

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

			System.out.println("JWT validated successfully");

			System.out.println("User authorized. Continuing to service.");

			return chain.filter(mutatedExchange);

		} catch (Exception ex) {

			System.out.println("Exception while validating JWT: " + ex.getMessage());

			return unauthorized(exchange, "Invalid or expired JWT token");
		}
	}

	// ================================================================
	// UNAUTHORIZED RESPONSE
	// ================================================================

	private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {

		System.out.println("Unauthorized: " + message);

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
=======
 
	private final CorsWebFilter corsWebFilter;
	private final JwtService jwtService;

	public JwtAuthFilter(JwtService jwtService, CorsWebFilter corsWebFilter) {
	    this.jwtService = jwtService;
	    this.corsWebFilter = corsWebFilter;
	}
	
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();
        System.out.println(" Request path: " + path);
 
        // Allow public auth paths
        if (path.startsWith("/api/v1/auth/")) {
            System.out.println(" Public path - skipping token validation");
            return chain.filter(exchange);
        }
    
        String token = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
 
        if (token == null || !token.startsWith("Bearer ")) {
            System.out.println(" No JWT token found in request headers.");
            return unauthorized(exchange, "Missing Authorization token in headers");
        }
 
        token = token.substring(7); // Extract token from "Bearer <token>"
 
        // ✅ Validate token
        if (!jwtService.validateToken(token)) {
            System.out.println(" Token is invalid");
            return unauthorized(exchange, "Invalid JWT token");
        }
 
        Claims claims = jwtService.extractAllClaims(token);
        String role = claims.get("role", String.class);
        Long userId = claims.get("userId", Long.class);
 
        System.out.println(" Token validated");
        System.out.println(" Extracted UserID: " + userId);
        System.out.println(" Extracted Role: " + role);
 
        if (role == null || userId == null) {
            System.out.println(" Token is missing required claims (role/userId)");
            return unauthorized(exchange, "Missing role or userId in token");
        }
 
        // ✅ Role-based access check
        if ("USER".equals(role) && !path.startsWith("/user/")) {
            System.out.println(" USER role not allowed to access: " + path);
            return unauthorized(exchange, "Access Denied: USER role not allowed");
        }
//        if ("MERCHANT".equals(role) && !path.startsWith("/merchant/")) {
//            System.out.println(" MERCHANT role not allowed to access: " + path);
//            return unauthorized(exchange, "Access Denied: MERCHANT role not allowed");
//        }
//        if ("ADMIN".equals(role) && !path.startsWith("/admin/")) {
//            System.out.println(" ADMIN role not allowed to access: " + path);
//            return unauthorized(exchange, "Access Denied: ADMIN role not allowed");
//        }
        final String finalToken = token;
        	
        
        ServerWebExchange mutatedExchange = exchange.mutate()
                .request(builder -> builder
                        .header("X-User-Id", String.valueOf(userId))
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + finalToken)
                        .build())
                .build();
 
        System.out.println(" Token validated and user authorized. Continuing to service.");
        return chain.filter(mutatedExchange);
    }
 
    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        System.out.println(" Unauthorized: " + message);
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().add(HttpHeaders.CONTENT_TYPE, "application/json");
        String body = String.format("{\"error\": \"%s\"}", message);
        return exchange.getResponse()
                .writeWith(Mono.just(exchange.getResponse().bufferFactory()
                        .wrap(body.getBytes(StandardCharsets.UTF_8))));
    }
 
    @Override
    public int getOrder() {
        return -1; // High priority
    }
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc
}