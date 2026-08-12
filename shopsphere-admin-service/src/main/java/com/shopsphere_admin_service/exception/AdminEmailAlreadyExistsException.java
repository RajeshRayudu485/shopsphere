package com.shopsphere_admin_service.exception;

public class AdminEmailAlreadyExistsException
        extends RuntimeException {

    public AdminEmailAlreadyExistsException(String message) {
        super(message);
    }
}