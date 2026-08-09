package com.shopsphere_auth_service.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.UUID;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.shopsphere_common_dtos.userservice.UserRegisterRequest;
import com.shopsphere_common_dtos.userservice.VerifyOtpRequest;
import com.shopsphere_common_dtos.userservice.VerifyOtpResponse;

@Service
public class OtpRedisService {

	private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(OtpRedisService.class);

	private final StringRedisTemplate redisTemplate;

	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	// OTP validity
	private static final Duration OTP_EXPIRATION = Duration.ofMinutes(5);

	// Registration verification token validity
	private static final Duration REGISTRATION_TOKEN_EXPIRATION = Duration.ofMinutes(15);

	private static final String OTP_PREFIX = "registration:otp:";

	private static final String VERIFICATION_TOKEN_PREFIX = "registration:verified:";

	public OtpRedisService(StringRedisTemplate redisTemplate) {

		this.redisTemplate = redisTemplate;
	}

	/**
	 * Generate and save OTP for email.
	 */
	public String saveGeneratedOtp(String email) {

		String otp = generateOtp();
		log.info("Registration OTP generated. email={}",email , "Otp Is ", otp);
		String key = OTP_PREFIX + normalizeEmail(email);

		redisTemplate.opsForValue().set(key, otp, OTP_EXPIRATION);

		log.info("Registration OTP generated. email={}", normalizeEmail(email));

		// Don't log the actual OTP in production.
		return otp;
	}

	/**
	 * Verify OTP entered by the user.
	 *
	 * If OTP is correct:
	 *
	 * 1. OTP is deleted. 2. Registration verification token is generated. 3. Token
	 * is stored in Redis. 4. Token is returned to caller.
	 */
	public VerifyOtpResponse verifyOtp(VerifyOtpRequest request) {

		String email = normalizeEmail(request.getEmail());

		String otpKey = OTP_PREFIX + email;

		String storedOtp = redisTemplate.opsForValue().get(otpKey);

		if (storedOtp == null) {

			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "OTP expired or not found");
		}

		if (!storedOtp.equals(request.getOtp())) {

			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid OTP");
		}

		/*
		 * OTP successfully verified.
		 *
		 * Delete OTP because it is one-time-use.
		 */
		redisTemplate.delete(otpKey);

		/*
		 * Generate registration verification token.
		 */
		String verificationToken = UUID.randomUUID().toString();

		String verificationKey = VERIFICATION_TOKEN_PREFIX + email;

		/*
		 * Keep this token until registration succeeds.
		 */
		redisTemplate.opsForValue().set(verificationKey, verificationToken, REGISTRATION_TOKEN_EXPIRATION);

		VerifyOtpResponse response = new VerifyOtpResponse();

		response.setVerificationToken(verificationToken);

		response.setMessage("OTP verified successfully");

		log.info("OTP verified successfully. email={}", email);

		return response;
	}

	/**
	 * Check whether registration verification token is valid.
	 *
	 * IMPORTANT: This method does NOT delete the token.
	 */
	public boolean verifyRegistrationToken(UserRegisterRequest request) {

		String email = normalizeEmail(request.getEmail());

		String verificationKey = VERIFICATION_TOKEN_PREFIX + email;

		String storedToken = redisTemplate.opsForValue().get(verificationKey);

		if (storedToken == null) {

			return false;
		}

		return storedToken.equals(request.getVerificationToken());
	}

	/**
	 * Delete registration verification token.
	 *
	 * Call this only after User Service successfully creates the user.
	 */
	public void deleteRegistrationToken(String email) {

		String verificationKey = VERIFICATION_TOKEN_PREFIX + normalizeEmail(email);

		redisTemplate.delete(verificationKey);
	}

	/**
	 * Check whether email has already been verified.
	 */
	public boolean isEmailVerified(String email) {

		String verificationKey = VERIFICATION_TOKEN_PREFIX + normalizeEmail(email);

		return Boolean.TRUE.equals(redisTemplate.hasKey(verificationKey));
	}

	/**
	 * Generate secure 6-digit OTP.
	 */
	private String generateOtp() {

		int otp = 100000 + SECURE_RANDOM.nextInt(900000);

		return String.valueOf(otp);
	}

	/**
	 * Normalize email.
	 */
	private String normalizeEmail(String email) {

		if (email == null) {
			return "";
		}

		return email.trim().toLowerCase();
	}
}
