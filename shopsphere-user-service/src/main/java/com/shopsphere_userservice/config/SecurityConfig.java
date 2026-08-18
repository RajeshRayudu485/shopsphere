package com.shopsphere_userservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

		return http.csrf(csrf -> csrf.disable())
<<<<<<< HEAD

				.authorizeHttpRequests(auth -> auth.requestMatchers("/error", "/api/v1/users/**").permitAll()
						.anyRequest().authenticated())

=======
				.authorizeHttpRequests(auth -> auth
						.requestMatchers("/error","/api/v1/users/register", "/api/v1/users/login", "/api/v1/users/check-email")
						.permitAll().anyRequest().authenticated())
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc
				.build();
	}
}
