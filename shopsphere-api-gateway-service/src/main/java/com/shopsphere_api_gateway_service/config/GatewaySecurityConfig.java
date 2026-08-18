package com.shopsphere_api_gateway_service.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsWebFilter;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.WebFilter;

@Configuration
@EnableWebFluxSecurity
public class GatewaySecurityConfig {

	@Bean
<<<<<<< HEAD
	public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {

		return http.csrf(ServerHttpSecurity.CsrfSpec::disable)
				.authorizeExchange(exchange -> exchange.anyExchange().permitAll()).build();
=======
	public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
		http
				// 1. Disable CSRF for REST APIs (Crucial: POST requests fail with 403 if CSRF
				// is enabled)
				.csrf(ServerHttpSecurity.CsrfSpec::disable)

				// 2. Permit all auth routes and error dispatches
				.authorizeExchange(exchanges -> exchanges.pathMatchers("/api/v1/auth/**", "/error").permitAll()
						.anyExchange().authenticated());

		return http.build();
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc
	}

	// Required by JwtAuthFilter constructor dependency injection
	@Bean
	public CorsWebFilter corsWebFilter() {
		CorsConfiguration config = new CorsConfiguration();
<<<<<<< HEAD

		config.addAllowedOriginPattern("*");
		config.addAllowedHeader("*");
		config.addAllowedMethod("*");

		// Use this only if you actually need credentials/cookies.
=======
		config.addAllowedOrigin("http://localhost:3000");
		config.addAllowedHeader("*");
		config.addAllowedMethod("*");
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc
		config.setAllowCredentials(true);

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", config);

		return new CorsWebFilter(source);
	}

	@Bean
	@LoadBalanced
	public WebClient.Builder webClientBuilder() {
		return WebClient.builder();
	}

	@Bean
	public WebFilter addUserIdHeaderFilter() {

		return (exchange, chain) -> {

			String userId = exchange.getAttribute("X-User-Id");

			if (userId != null) {

				ServerHttpRequest request = exchange.getRequest().mutate().header("X-User-Id", userId).build();
				return chain.filter(exchange.mutate().request(request).build());
			}

			return chain.filter(exchange);
		};
	}
}