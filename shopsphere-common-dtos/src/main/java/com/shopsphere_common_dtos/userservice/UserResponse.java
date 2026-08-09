package com.shopsphere_common_dtos.userservice;

public class UserResponse {
	private String token;
	private Long id;
	private String email;
	private String role;

	// Default No-Arg Constructor (Required for Jackson / Deserialization)
	public UserResponse() {
	}

	// 4-Arg Constructor (With Token)
	public UserResponse(String token, Long id, String email, String role) {
		this.token = token;
		this.id = id;
		this.email = email;
		this.role = role;
	}

	// 3-Arg Constructor (Without Token - fixes the previous Unresolved compilation
	// error)
	public UserResponse(Long id, String email, String role) {
		this.id = id;
		this.email = email;
		this.role = role;
	}

	// Getters and Setters
	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}
}