package com.shopsphere_userservice.serviceImpl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.shopsphere_common_dtos.userservice.UserProfileResponse;
import com.shopsphere_userservice.entity.User;
import com.shopsphere_userservice.repository.UserRepository;
import com.shopsphere_userservice.service.UserProfileService;

@Service
public class UserProfileServiceImpl implements UserProfileService {

	private static final Logger logger = LoggerFactory.getLogger(UserProfileServiceImpl.class);

	private final UserRepository userRepository;

	public UserProfileServiceImpl(UserRepository userRepository) {
		super();
		this.userRepository = userRepository;
	}

	@Override
	public UserProfileResponse getUserById(Long userId) {

		logger.info("Fetching user profile. userId={}", userId);

		try {

			logger.debug("Searching user in database. userId={}", userId);

			User user = userRepository.findById(userId).orElseThrow(() -> {
				logger.warn("User not found. userId={}", userId);

				return new RuntimeException("User not found with id: " + userId);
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

		} catch (Exception e) {

			logger.error("Error while fetching user profile. userId={}", userId, e);

			throw e;
		}
	}
}