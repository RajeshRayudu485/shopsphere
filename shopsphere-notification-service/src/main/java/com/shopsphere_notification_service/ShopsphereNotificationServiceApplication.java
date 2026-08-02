package com.shopsphere_notification_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class ShopsphereNotificationServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ShopsphereNotificationServiceApplication.class, args);
	}

}
