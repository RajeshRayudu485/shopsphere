package com.shopsphere_notification_service.serviceImpl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.shopsphere_notification_service.helper.EmailService;
import com.shopsphere_notification_service.service.OtpService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class OtpServiceImpl implements OtpService {

	private static final Logger log = LoggerFactory.getLogger(OtpService.class);

	private final EmailService emailService;

	public OtpServiceImpl(EmailService emailService) {
		this.emailService = emailService;
	}

	public String sendOtpEmail(String email, String otp) {

		log.info("========== SEND OTP EMAIL START ==========");

		log.info("Preparing OTP email for user: {}", email);

		try {

			log.info("Calling EmailService to send OTP email");

			emailService.sendOtpEmail(email, "ShopSphere OTP Verification",
					"Your OTP is: " + otp + "\n\nOTP expires in 5 minutes.");

			log.info("OTP email sent successfully to: {}", email);

			log.info("========== SEND OTP EMAIL END ==========");

			return "OTP Is  Sent To Email Successfully";

		} catch (Exception e) {

			log.error("Failed to send OTP email for: {}", email, e);

			throw e;
		}
	}

	@Override
	public String sendPasswordResetEmail(String email, String token) {

		log.info("========== SEND PASSWORD RESET EMAIL START ==========");

		log.info("Preparing password reset email for user: {}", email);

		try {

			log.info("Calling EmailService to send password reset email");

			String resetLink = "http://localhost:3000/reset-password?token=" + token;

			emailService.sendOtpEmail(email, "ShopSphere Password Reset",
					"Hello,\n\n" + "We received a request to reset your ShopSphere password.\n\n"
							+ "Click the link below to reset your password:\n\n" + resetLink + "\n\n"
							+ "This password reset link will expire in 15 minutes.\n\n"
							+ "If you did not request a password reset, " + "please ignore this email.\n\n"
							+ "Regards,\n" + "ShopSphere Team");

			log.info("Password reset email sent successfully to: {}", email);

			log.info("========== SEND PASSWORD RESET EMAIL END ==========");

			return "Password reset link sent to email successfully";

		} catch (Exception e) {

			log.error("Failed to send password reset email for: {}", email, e);

			throw e;
		}
	}
}
