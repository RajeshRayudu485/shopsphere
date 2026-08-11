package com.shopsphere_userservice.serviceImpl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.shopsphere_common_dtos.userservice.UserProfileResponse;
import com.shopsphere_common_dtos.userservice.UserProfileUpdateRequest;
import com.shopsphere_userservice.entity.User;
import com.shopsphere_userservice.exception.UserNotFoundException;
import com.shopsphere_userservice.repository.UserRepository;
import com.shopsphere_userservice.service.UserProfileService;

@Service
public class UserProfileServiceImpl implements UserProfileService {

	private static final Logger logger = LoggerFactory.getLogger(UserProfileServiceImpl.class);

	private final UserRepository userRepository;

	public UserProfileServiceImpl(UserRepository userRepository) {

		this.userRepository = userRepository;
	}

	@Override
	public UserProfileResponse getUserById(Long userId) {

		logger.info("Fetching user profile. userId={}", userId);

		User user = userRepository.findById(userId).orElseThrow(() -> {

			logger.warn("User not found. userId={}", userId);

			return new UserNotFoundException("User not found");
		});

		logger.info("User found successfully. userId={}", userId);

		UserProfileResponse response = new UserProfileResponse();

		response.setId(user.getId());
		response.setEmail(user.getEmail());
		response.setFirstName(user.getFirstName());
		response.setLastName(user.getLastName());
		response.setPhoneNumber(user.getPhoneNumber());
		response.setRole(user.getRole());

		logger.info("User profile response created successfully. userId={}", userId);

		return response;
	}
	// ============================================================
	// PUT USER PROFILE
	// ============================================================

	@Override
	public UserProfileResponse updateUserProfile(Long userId, UserProfileUpdateRequest request) {

		logger.info("Updating complete user profile using PUT. userId={}", userId);

		User user = userRepository.findById(userId).orElseThrow(() -> {

			logger.warn("User not found while updating profile. userId={}", userId);

			return new UserNotFoundException("User not found");
		});

		logger.info("User found successfully. userId={}", userId);

		// PUT = complete update
		user.setFirstName(request.getFirstName());
		user.setLastName(request.getLastName());
		user.setPhoneNumber(request.getPhoneNumber());

		logger.info("Saving updated user profile. userId={}", userId);

		User updatedUser = userRepository.save(user);

		logger.info("User profile updated successfully using PUT. userId={}", userId);

		UserProfileResponse response = new UserProfileResponse();

		response.setId(updatedUser.getId());
		response.setEmail(updatedUser.getEmail());
		response.setFirstName(updatedUser.getFirstName());
		response.setLastName(updatedUser.getLastName());
		response.setPhoneNumber(updatedUser.getPhoneNumber());
		response.setRole(updatedUser.getRole());

		logger.info("PUT user profile response created successfully. userId={}", userId);

		return response;
	}

	// ============================================================
	// PATCH USER PROFILE
	// ============================================================

	@Override
	public UserProfileResponse patchUserProfile(Long userId, UserProfileUpdateRequest request) {

		logger.info("Partially updating user profile using PATCH. userId={}", userId);

		User user = userRepository.findById(userId).orElseThrow(() -> {

			logger.warn("User not found while patching profile. userId={}", userId);

			return new UserNotFoundException("User not found");
		});

		logger.info("User found successfully. userId={}", userId);

		// PATCH = update only fields that are provided

		if (request.getFirstName() != null) {

			logger.info("Updating firstName. userId={}", userId);

			user.setFirstName(request.getFirstName());
		}

		if (request.getLastName() != null) {

			logger.info("Updating lastName. userId={}", userId);

			user.setLastName(request.getLastName());
		}

		if (request.getPhoneNumber() != null) {

			logger.info("Updating phoneNumber. userId={}", userId);

			user.setPhoneNumber(request.getPhoneNumber());
		}

		logger.info("Saving partially updated user profile. userId={}", userId);

		User updatedUser = userRepository.save(user);

		logger.info("User profile patched successfully. userId={}", userId);

		UserProfileResponse response = new UserProfileResponse();

		response.setId(updatedUser.getId());
		response.setEmail(updatedUser.getEmail());
		response.setFirstName(updatedUser.getFirstName());
		response.setLastName(updatedUser.getLastName());
		response.setPhoneNumber(updatedUser.getPhoneNumber());
		response.setRole(updatedUser.getRole());

		logger.info("PATCH user profile response created successfully. userId={}", userId);

		return response;
	}
}