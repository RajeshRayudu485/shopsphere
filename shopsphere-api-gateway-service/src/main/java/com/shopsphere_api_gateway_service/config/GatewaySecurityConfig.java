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
	public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {

	    return http
	            // Disable CSRF for REST APIs
	            .csrf(ServerHttpSecurity.CsrfSpec::disable)

	            // Permit ALL requests at Gateway
	            .authorizeExchange(exchanges -> exchanges
	                    .anyExchange().permitAll()
	            )

	            .build();
	}
	// Required by JwtAuthFilter constructor dependency injection
	@Bean
	public CorsWebFilter corsWebFilter() {

		CorsConfiguration config = new CorsConfiguration();

		config.addAllowedOriginPattern("*");
		config.addAllowedHeader("*");
		config.addAllowedMethod("*");

		// Use credentials only when cookies/auth credentials are required.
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