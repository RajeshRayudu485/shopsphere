package com.shopsphere_client_service.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.reactive.function.client.ClientRequest;
import org.springframework.web.reactive.function.client.WebClient;

import jakarta.servlet.http.HttpServletRequest;

@Configuration
public class WebClientConfig {

    @Bean
    @LoadBalanced
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }
    @Bean
    public WebClient webClient(WebClient.Builder builder) {
        return builder
            .filter((request, next) -> {
                ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
                if (attrs != null) {
                    HttpServletRequest servletRequest = attrs.getRequest();
                    String userId = servletRequest.getHeader("X-User-Id");
                    String auth = servletRequest.getHeader("Authorization");

                    ClientRequest.Builder requestBuilder = ClientRequest.from(request);
                    if (userId != null) requestBuilder.header("X-User-Id", userId);
                    if (auth != null) requestBuilder.header("Authorization", auth);

                    return next.exchange(requestBuilder.build());
                }
                return next.exchange(request);
            })
            .build();
    }
}