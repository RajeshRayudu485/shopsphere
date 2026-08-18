package com.shopsphere_userservice.serviceImpl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopsphere_common_dtos.userservice.UserRegisterRequest;
import com.shopsphere_userservice.entity.User;
<<<<<<< HEAD
import com.shopsphere_userservice.exception.UserNotFoundException;
=======
import com.shopsphere_userservice.exception.EmailAlreadyExistsException;
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc
import com.shopsphere_userservice.repository.UserRepository;
import com.shopsphere_userservice.service.UserRegistartionService;

import jakarta.transaction.Transactional;

@Service
public class UserRegistrationServiceImpl implements UserRegistartionService {

    private static final Logger log = LoggerFactory.getLogger(UserRegistrationServiceImpl.class);

<<<<<<< HEAD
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
=======
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserRegistrationServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public String registerUser(UserRegisterRequest request) {
        log.info("Starting user persistence for email: {}", request.getEmail());
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc

        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Registration failed. Email already exists: {}", request.getEmail());
            throw new EmailAlreadyExistsException("Email " + request.getEmail() + " is already registered");
        }

<<<<<<< HEAD
		// ========================================================
		// 1. Check email
		// ========================================================

		if (userRepository.existsByEmail(request.getEmail())) {

			log.warn("Registration failed. Email already exists: {}", request.getEmail());

			throw new RuntimeException("Email already registered");
		}

		// ========================================================
		// 2. Check mobile number
		// ========================================================

		if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {

			log.warn("Registration failed. Mobile number already exists: {}", request.getPhoneNumber());

			throw new RuntimeException("Mobile number already registered");
		}

		// ========================================================
		// 3. Create user
		// ========================================================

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

		// ========================================================
		// 4. Save user
		// ========================================================

		userRepository.save(user);

		log.info("User saved successfully with email: {}", request.getEmail());

		return "User registered successfully";
	}

	// ============================================================
	// UPDATE PASSWORD
	// ============================================================

	@Override
	@Transactional
	public void updatePassword(String email, String newPassword) {

		log.info("Password update started for email: {}", email);

		// ========================================================
		// 1. Find user
		// ========================================================

		User user = userRepository.findByEmail(email).orElseThrow(() -> {

			log.warn("Password update failed. User not found. email={}", email);

			return new UserNotFoundException("User not found");
		});

		// ========================================================
		// 2. Encode new password
		// ========================================================

		String encodedPassword = passwordEncoder.encode(newPassword);

		// ========================================================
		// 3. Update password
		// ========================================================

		user.setPassword(encodedPassword);

		// ========================================================
		// 4. Save
		// ========================================================

		userRepository.save(user);

		log.info("Password updated successfully for email: {}", email);
	}
=======
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setPhoneNumber(request.getPhoneNumber());
        
        // Defaults for email-verified registration flow
        user.setEnabled(true);
        user.setEmailVerified(true);
        
        // Role assignment
        user.setRole(request.getRole() != null ? request.getRole() : "ROLE_USER");

        userRepository.save(user);

        log.info("User persisted successfully with ID: {}", user.getId());
        return "User registered successfully";
    }
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc
}