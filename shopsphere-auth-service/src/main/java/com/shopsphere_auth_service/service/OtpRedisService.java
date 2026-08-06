package com.shopsphere_auth_service.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;

import com.shopsphere_common_dtos.userservice.EmailRequest;
import com.shopsphere_common_dtos.userservice.SendOtpRequest;
import com.shopsphere_common_dtos.userservice.UserRegisterRequest;
import com.shopsphere_common_dtos.userservice.VerifyOtpRequest;
import com.shopsphere_common_dtos.userservice.VerifyOtpResponse;

@Service
public class OtpRedisService {

	private static final Logger log = LoggerFactory.getLogger(OtpRedisService.class);

	private final RedisTemplate<String, String> redisTemplate;

	private final WebClient.Builder webClientBuilder;

	public OtpRedisService(RedisTemplate<String, String> redisTemplate, WebClient.Builder webClientBuilder) {
		this.redisTemplate = redisTemplate;
		this.webClientBuilder = webClientBuilder;
	}

	// --- LOW-LEVEL REDIS OPERATIONS ---

	public void saveOtp(String email, String otp) {

		String key = "otp:email:" + email;

		log.info("Saving OTP to Redis for key: {}", key);

		redisTemplate.opsForValue().set(key, otp, Duration.ofMinutes(5));
	}

	public boolean checkOtpInRedis(String email, String otp) {

		String key = "otp:email:" + email;

		log.info("Checking OTP in Redis for key: {}", key);

		String storedOtp = redisTemplate.opsForValue().get(key);

		if (storedOtp != null && storedOtp.equals(otp)) {

			log.info("OTP match successful. Deleting key: {}", key);

			redisTemplate.delete(key);

			return true;
		}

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