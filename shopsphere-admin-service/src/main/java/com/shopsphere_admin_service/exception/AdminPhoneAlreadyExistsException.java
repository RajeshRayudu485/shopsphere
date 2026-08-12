package com.shopsphere_admin_service.exception;

public class AdminPhoneAlreadyExistsException extends RuntimeException {

    public AdminPhoneAlreadyExistsException(String message) {
        super(message);
    }
}