package com.shopsphere_userservice.serviceImpl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.shopsphere_common_dtos.userservice.UserRegisterRequest;
import com.shopsphere_userservice.entity.User;
import com.shopsphere_userservice.repository.UserRepository;
import com.shopsphere_userservice.service.UserRegistartionService;

import jakarta.transaction.Transactional;

@Service
public class UserRegistrationServiceImpl implements UserRegistartionService {

	private static final Logger log = LoggerFactory.getLogger(UserRegistrationServiceImpl.class);

	private final UserRepository userRepository;

	private final PasswordEncoder passwordEncoder;

	public UserRegistrationServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		super();
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	@Transactional
	public String registerUser(UserRegisterRequest request) {

		log.info("User registration started for email: {}", request.getEmail());

		try {

			// Check if email already exists
			if (userRepository.existsByEmail(request.getEmail())) {

				log.warn("Registration failed. Email already exists: {}", request.getEmail());

				return "Email already registered";
			}

			// Check if mobile number already exists
			if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {

				log.warn("Registration failed. Mobile number already exists: {}", request.getPhoneNumber());

				return "Mobile number already registered";
			}

			log.info("Creating new user for email: {}", request.getEmail());

			User user = new User();

			user.setFirstName(request.getFirstName());
			user.setLastName(request.getLastName());
			user.setEmail(request.getEmail());

			user.setPassword(passwordEncoder.encode(request.getPassword()));

			user.setPhoneNumber(request.getPhoneNumber());

			user.setRole(request.getRole() != null ? request.getRole() : "USER");

			user.setEnabled(true);
			user.setEmailVerified(true);

			userRepository.save(user);

			log.info("User saved successfully with email: {}", request.getEmail());

			return "User registered successfully";

		} catch (Exception e) {

			log.error("User registration failed for email: {}", request.getEmail(), e);

			throw new RuntimeException("Failed to register user");
		}
	}

}
