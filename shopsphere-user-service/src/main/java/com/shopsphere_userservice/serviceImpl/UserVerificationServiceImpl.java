package com.shopsphere_userservice.serviceImpl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopsphere_common_dtos.userservice.LoginRequest;
import com.shopsphere_common_dtos.userservice.UserResponse;
import com.shopsphere_userservice.exception.UserNotFoundException;
import com.shopsphere_userservice.repository.UserRepository;
import com.shopsphere_userservice.service.UserLoginService;
import com.shopsphere_userservice.service.UserVerficationService;


@Service
public class UserVerificationServiceImpl implements UserVerficationService {

    private static final Logger logger = LoggerFactory.getLogger(UserVerificationServiceImpl.class);

    private final UserRepository userRepository;

    public UserVerificationServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public boolean checkEmail(String email) {
        logger.info("Executing database check for email: {}", email);
        return userRepository.existsByEmail(email);
    }

 // ============================================================
 	// CHECK PHONE NUMBER
 	// ============================================================

 	@Override
 	public boolean existsByPhoneNumber(String phoneNumber) {

 		logger.info("Checking phone number exists: {}", phoneNumber);

 		boolean exists = userRepository.existsByPhoneNumber(phoneNumber);

 		logger.info("Phone number exists: {}", exists);

 		return exists;
 	}

 	// ============================================================
 	// GET USER BY ID
 	// ============================================================

 	@Override
 	public UserResponse getUserById(Long userId) {

 		logger.info("Fetching user by userId={}", userId);

 		return userRepository.findById(userId).map(user -> {

 			logger.info("User found. userId={}, email={}", user.getId(), user.getEmail());

 			return new UserResponse(null, user.getId(), user.getEmail(), user.getRole());
 		}).orElseThrow(() -> {

 			logger.warn("User not found. userId={}", userId);

 			return new UserNotFoundException("User not found");
 		});
 	}
}