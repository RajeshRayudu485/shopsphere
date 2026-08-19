package com.shopsphere_userservice.serviceImpl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopsphere_common_dtos.userservice.UserRegisterRequest;
import com.shopsphere_userservice.entity.User;
import com.shopsphere_userservice.exception.EmailAlreadyExistsException;
import com.shopsphere_userservice.exception.UserNotFoundException;
import com.shopsphere_userservice.repository.UserRepository;
import com.shopsphere_userservice.service.UserRegistartionService;

@Service
public class UserRegistrationServiceImpl implements UserRegistartionService {

	private static final Logger log = LoggerFactory.getLogger(UserRegistrationServiceImpl.class);

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public UserRegistrationServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {

		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	// ============================================================
	// REGISTER USER
	// ============================================================

	@Override
	@Transactional
	public String registerUser(UserRegisterRequest request) {

		log.info("Starting user registration for email: {}", request.getEmail());

		// Check email
		if (userRepository.existsByEmail(request.getEmail())) {

			log.warn("Registration failed. Email already exists: {}", request.getEmail());

			throw new EmailAlreadyExistsException("Email " + request.getEmail() + " is already registered");
		}

		// Check mobile number
		if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {

			log.warn("Registration failed. Mobile number already exists: {}", request.getPhoneNumber());

			throw new RuntimeException("Mobile number already registered");
		}

		// Create user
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

		// Save user
		userRepository.save(user);

		log.info("User persisted successfully with ID: {}", user.getId());

		return "User registered successfully";
	}

	// ============================================================
	// UPDATE PASSWORD
	// ============================================================

	@Override
	@Transactional
	public void updatePassword(String email, String newPassword) {

		log.info("Password update started for email: {}", email);

		User user = userRepository.findByEmail(email).orElseThrow(() -> {

			log.warn("Password update failed. User not found. email={}", email);

			return new UserNotFoundException("User not found");
		});

		String encodedPassword = passwordEncoder.encode(newPassword);

		user.setPassword(encodedPassword);

		userRepository.save(user);

		log.info("Password updated successfully for email: {}", email);
	}
}