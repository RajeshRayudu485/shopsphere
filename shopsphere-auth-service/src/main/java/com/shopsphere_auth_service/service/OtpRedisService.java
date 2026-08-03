package com.shopsphere_auth_service.service;

import java.time.Duration;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.shopsphere_common_dtos.userservice.UserRegisterRequest;

@Service
public class OtpRedisService {

	private final RedisTemplate<String, String> redisTemplate;

	public OtpRedisService(RedisTemplate<String, String> redisTemplate) {
		this.redisTemplate = redisTemplate;
	}

	public void saveOtp(String email, String otp) {

		String key = "otp:email:" + email;

		redisTemplate.opsForValue().set(key, otp, Duration.ofMinutes(5));
	}

	public boolean verifyOtp(String email, String otp) {

		String key = "otp:email:" + email;

		String storedOtp = redisTemplate.opsForValue().get(key);

		if (storedOtp != null && storedOtp.equals(otp)) {

			redisTemplate.delete(key);

			return true;
		}

		return false;

	}
}