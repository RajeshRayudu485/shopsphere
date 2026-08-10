package com.shopsphere_notification_service.service;

public interface OtpService {

	String sendOtpEmail(String email, String otp);

	String sendPasswordResetEmail(String email, String token);

}
