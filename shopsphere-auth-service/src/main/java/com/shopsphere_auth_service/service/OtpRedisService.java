package com.shopsphere_auth_service.service;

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

	private final StringRedisTemplate redisTemplate;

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
        System.out.println("=========================================="+otp+"=======================================================");
		String key = OTP_PREFIX + normalizeEmail(email);

		redisTemplate.opsForValue().set(key, otp, OTP_EXPIRATION);

		return otp;
	}

	/**
	 * Verify OTP entered by the user.
	 *
	 * If OTP is correct: 1. OTP is deleted. 2. A separate registration verification
	 * token is generated. 3. That token is stored in Redis. 4. Token is returned to
	 * the caller.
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
		 * OTP has now been successfully verified.
		 *
		 * Delete the OTP itself because OTP should be one-time-use.
		 */
		redisTemplate.delete(otpKey);

		/*
		 * Generate a separate token for completing registration.
		 */
		String verificationToken = UUID.randomUUID().toString();

		String verificationKey = VERIFICATION_TOKEN_PREFIX + email;

		/*
		 * IMPORTANT:
		 *
		 * Do NOT delete this token inside verifyRegistrationToken().
		 *
		 * It must remain available if registration fails for another reason, for
		 * example:
		 *
		 * - mobile already exists - database error - validation problem
		 */
		redisTemplate.opsForValue().set(verificationKey, verificationToken, REGISTRATION_TOKEN_EXPIRATION);

		VerifyOtpResponse response = new VerifyOtpResponse();

		response.setVerificationToken(verificationToken);
		response.setMessage("OTP verified successfully");

		return response;
	}

	/**
	 * Check whether the registration verification token is valid.
	 *
	 * IMPORTANT: This method DOES NOT delete the token.
	 *
	 * The token should only be deleted after the user is successfully created in
	 * User Service.
	 */
	public boolean verifyRegistrationToken(UserRegisterRequest request) {

		String email = normalizeEmail(request.getEmail());

		String verificationKey = VERIFICATION_TOKEN_PREFIX + email;

		String storedToken = redisTemplate.opsForValue().get(verificationKey);

		if (storedToken == null) {

			return false;
		}

		if (!storedToken.equals(request.getVerificationToken())) {

			return false;
		}

		/*
		 * DO NOT DELETE TOKEN HERE.
		 *
		 * Registration may still fail because of:
		 *
		 * - duplicate mobile - duplicate email - database error
		 *
		 * The user should not have to verify email again in those cases.
		 */

		return true;
	}

	/**
	 * Delete registration verification token.
	 *
	 * Call this ONLY after User Service successfully creates the user.
	 */
	public void deleteRegistrationToken(String email) {

		String verificationKey = VERIFICATION_TOKEN_PREFIX + normalizeEmail(email);

		redisTemplate.delete(verificationKey);
	}

	/**
	 * Optional helper to check whether email has already been verified.
	 */
	public boolean isEmailVerified(String email) {

		String verificationKey = VERIFICATION_TOKEN_PREFIX + normalizeEmail(email);

		return redisTemplate.hasKey(verificationKey);
	}

	/**
	 * Generate 6-digit OTP.
	 */
	private String generateOtp() {

		int otp = 100000 + (int) (Math.random() * 900000);

		return String.valueOf(otp);
	}

	/**
	 * Normalize email so that:
	 *
	 * Test@Email.com
	 *
	 * and
	 *
	 * test@email.com
	 *
	 * are treated as the same email.
	 */
	private String normalizeEmail(String email) {

		if (email == null) {
			return "";
		}

		return email.trim().toLowerCase();
	}
}