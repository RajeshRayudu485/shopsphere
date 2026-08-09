//package com.shopsphere_client_service.controller;
//
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//import org.springframework.web.reactive.function.client.WebClient;
//
//@RestController
//@RequestMapping("/client")
//public class UserController {
//
//	  private final WebClient webClient;
//
//	    public UserController(WebClient.Builder builder) {
//	        this.webClient = builder
//	                .baseUrl("http://SHOPSPHERE-AUTH-SERVICE")
//	                .build();
//	    }
//
//
//	    @GetMapping("/hello")
//	    public String hello() {
//
//	        String response = webClient.get()
//	                .uri("/api/v1/auth/hello")
//	                .retrieve()
//	                .bodyToMono(String.class)
//	                .block();
//
//	        return "Client says: " + response;
//	    }
//}