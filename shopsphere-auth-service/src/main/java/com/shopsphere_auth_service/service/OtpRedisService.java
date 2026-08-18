package com.shopsphere_auth_service.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.UUID;

<<<<<<< HEAD
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.shopsphere_common_dtos.admin_service.AdminRegisterRequest;
=======
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;

import com.shopsphere_common_dtos.userservice.EmailRequest;
import com.shopsphere_common_dtos.userservice.SendOtpRequest;
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc
import com.shopsphere_common_dtos.userservice.UserRegisterRequest;
import com.shopsphere_common_dtos.userservice.VerifyOtpRequest;
import com.shopsphere_common_dtos.userservice.VerifyOtpResponse;

@Service
public class OtpRedisService {

<<<<<<< HEAD
	private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(OtpRedisService.class);

	private final StringRedisTemplate redisTemplate;

	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	// OTP validity
	private static final Duration OTP_EXPIRATION = Duration.ofMinutes(5);

	// Registration verification token validity
	private static final Duration REGISTRATION_TOKEN_EXPIRATION = Duration.ofMinutes(15);

	private static final String OTP_PREFIX = "registration:otp:";

	private static final String VERIFICATION_TOKEN_PREFIX = "registration:verified:";

	// Password reset token validity
	private static final Duration PASSWORD_RESET_TOKEN_EXPIRATION = Duration.ofMinutes(15);

	private static final String PASSWORD_RESET_TOKEN_PREFIX = "password-reset:token:";

	public OtpRedisService(StringRedisTemplate redisTemplate) {

=======
	private static final Logger log = LoggerFactory.getLogger(OtpRedisService.class);

	private final RedisTemplate<String, String> redisTemplate;

	private final WebClient.Builder webClientBuilder;

	public OtpRedisService(RedisTemplate<String, String> redisTemplate, WebClient.Builder webClientBuilder) {
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc
		this.redisTemplate = redisTemplate;
		this.webClientBuilder = webClientBuilder;
	}

<<<<<<< HEAD
	/**
	 * Generate and save OTP for email.
	 */
	public String saveGeneratedOtp(String email) {
=======
	// --- LOW-LEVEL REDIS OPERATIONS ---

	public void saveOtp(String email, String otp) {
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc

		String otp = generateOtp();
		log.info("Registration OTP generated. email={}", email, "Otp Is ", otp);
		String key = OTP_PREFIX + normalizeEmail(email);

<<<<<<< HEAD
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
=======
		log.info("Saving OTP to Redis for key: {}", key);

		redisTemplate.opsForValue().set(key, otp, Duration.ofMinutes(5));
	}

	public boolean checkOtpInRedis(String email, String otp) {
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc

		String email = normalizeEmail(request.getEmail());

<<<<<<< HEAD
		String otpKey = OTP_PREFIX + email;
=======
		log.info("Checking OTP in Redis for key: {}", key);

		String storedOtp = redisTemplate.opsForValue().get(key);
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc

		String storedOtp = redisTemplate.opsForValue().get(otpKey);

<<<<<<< HEAD
		if (storedOtp == null) {
=======
			log.info("OTP match successful. Deleting key: {}", key);

			redisTemplate.delete(key);
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc

			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "OTP expired or not found");
		}

<<<<<<< HEAD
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
	 * Check whether registration verification token is valid.
	 *
	 * IMPORTANT: This method does NOT delete the token.
	 */
	public boolean verifyRegistrationTokenForAdmin(AdminRegisterRequest request) {

		String email = normalizeEmail(request.getEmail());

		String verificationKey = VERIFICATION_TOKEN_PREFIX + email;

		String storedToken = redisTemplate.opsForValue().get(verificationKey);

		String receivedToken = request.getVerificationToken();

		log.info("ADMIN TOKEN CHECK: email={}, receivedPresent={}, storedPresent={}", email,
				receivedToken != null && !receivedToken.isBlank(), storedToken != null && !storedToken.isBlank());

		if (storedToken == null) {

			log.warn("ADMIN TOKEN NOT FOUND IN REDIS. key={}", verificationKey);

			return false;
		}

		if (receivedToken == null || receivedToken.isBlank()) {

			log.warn("ADMIN TOKEN NOT RECEIVED FROM CLIENT");

			return false;
		}

		boolean matches = storedToken.equals(receivedToken);

		log.info("ADMIN TOKEN MATCHES REDIS: {}", matches);

		return matches;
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

	/**
	 * Save password reset token in Redis.
	 *
	 * Redis: password-reset:token:<token> -> email
	 *
	 * Token automatically expires after 15 minutes.
	 */
	public void savePasswordResetToken(String email, String token) {

		String normalizedEmail = normalizeEmail(email);

		String key = PASSWORD_RESET_TOKEN_PREFIX + token;

		redisTemplate.opsForValue().set(key, normalizedEmail, PASSWORD_RESET_TOKEN_EXPIRATION);

		log.info("Password reset token saved successfully. email={}", normalizedEmail);
	}

	/**
	 * Get email associated with password reset token.
	 *
	 * Returns null when the token does not exist or has expired.
	 */
	public String getEmailByPasswordResetToken(String token) {

		if (token == null || token.isBlank()) {

			return null;
		}

		String key = PASSWORD_RESET_TOKEN_PREFIX + token;

		String email = redisTemplate.opsForValue().get(key);

		if (email == null || email.isBlank()) {

			log.warn("Password reset token not found or expired");

			return null;
		}

		log.info("Password reset token validated successfully");

		return email;
	}

	/**
	 * Delete password reset token.
	 *
	 * Call this only after User Service successfully updates the password.
	 */
	public void deletePasswordResetToken(String token) {

		if (token == null || token.isBlank()) {

			return;
		}

		String key = PASSWORD_RESET_TOKEN_PREFIX + token;

		Boolean deleted = redisTemplate.delete(key);

		if (Boolean.TRUE.equals(deleted)) {

			log.info("Password reset token deleted successfully");

		} else {

			log.warn("Password reset token was not found while deleting");
		}
	}

}
=======
		log.warn("OTP mismatch or expired for key: {}", key);

		return false;
	}

	public void saveVerificationToken(String token, String email) {

		String key = "verified:token:" + token;

		log.info("Saving verification token for email: {}", email);

		redisTemplate.opsForValue().set(key, email, Duration.ofMinutes(10));
	}

	public boolean validateVerificationToken(String token, String email) {

		String key = "verified:token:" + token;

		log.info("Validating verification token: {}", key);

		String storedEmail = redisTemplate.opsForValue().get(key);

		if (storedEmail != null && storedEmail.equalsIgnoreCase(email)) {

			log.info("Verification token valid. Deleting token.");

			redisTemplate.delete(key);

			return true;
		}

		log.warn("Invalid verification token for email: {}", email);

		return false;
	}

	// --- OTP GENERATION ONLY ---

	public String generateOtp() {

		return String.format("%06d", new SecureRandom().nextInt(1000000));
	}

	// --- HIGH-LEVEL WORKFLOW METHODS ---

	public void saveGeneratedOtp(String email) {

		String otp = generateOtp();
        System.out.println("============================================="+otp+"==========================================");
		saveOtp(email, otp);

		EmailRequest emailRequest = new EmailRequest();
		emailRequest.setEmail(email);
		emailRequest.setOtp(otp);

		webClientBuilder.build().post().uri("http://SHOPSPHERE-NOTIFICATION-SERVICE/api/v1/notifications/send-otp")
				.bodyValue(emailRequest).retrieve().bodyToMono(String.class).block();
	}

	public VerifyOtpResponse verifyOtp(VerifyOtpRequest request) {

		log.info("Received OTP verification request for email: {}", request.getEmail());

		boolean isValid = checkOtpInRedis(request.getEmail(), request.getOtp());

		if (!isValid) {

			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired OTP");
		}

		String verificationToken = UUID.randomUUID().toString();
		System.out.println(verificationToken);

		saveVerificationToken(verificationToken, request.getEmail());

		return new VerifyOtpResponse(verificationToken, "OTP verified successfully");
	}

	public boolean verifyRegistrationToken(UserRegisterRequest request) {

		return validateVerificationToken(request.getVerificationToken(), request.getEmail());
	}

}
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc
