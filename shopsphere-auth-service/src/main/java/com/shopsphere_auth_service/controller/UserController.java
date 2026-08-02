package com.shopsphere_auth_service.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/auth")
public class UserController {

	@GetMapping("/hello")
	public String greetings() {
		return "Hello Welcome To ShopSphere ! What do you want ";
	}
}
