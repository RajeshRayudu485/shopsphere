package com.shopsphere_admin_service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(AdminEmailAlreadyExistsException.class)
	public ResponseEntity<?> handleEmailAlreadyExists(AdminEmailAlreadyExistsException ex) {

		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(Map.of("status", 409, "error", "Conflict", "message", ex.getMessage()));
	}

	@ExceptionHandler(AdminPhoneAlreadyExistsException.class)
	public ResponseEntity<?> handlePhoneAlreadyExists(AdminPhoneAlreadyExistsException ex) {

		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(Map.of("status", 409, "error", "Conflict", "message", ex.getMessage()));
	}
}