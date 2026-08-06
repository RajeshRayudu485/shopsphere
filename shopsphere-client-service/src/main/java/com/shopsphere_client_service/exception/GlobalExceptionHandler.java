package com.shopsphere_client_service.exception;

import feign.FeignException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
	@ExceptionHandler(FeignException.class)
	public ResponseEntity<String> handleFeignException(FeignException ex) {

		HttpStatus status = HttpStatus.resolve(ex.status());

		if (status == null) {
			status = HttpStatus.INTERNAL_SERVER_ERROR;
		}

		String responseBody = ex.contentUTF8();

		return ResponseEntity.status(status).contentType(MediaType.APPLICATION_JSON).body(responseBody);
	}
}