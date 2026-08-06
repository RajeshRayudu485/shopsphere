package com.shopsphere_userservice.serviceImpl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopsphere_common_dtos.userservice.UserRegisterRequest;
import com.shopsphere_userservice.entity.User;
import com.shopsphere_userservice.exception.EmailAlreadyExistsException;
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

    @Override
    @Transactional
    public String registerUser(UserRegisterRequest request) {
        log.info("Starting user persistence for email: {}", request.getEmail());

        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Registration failed. Email already exists: {}", request.getEmail());
            throw new EmailAlreadyExistsException("Email " + request.getEmail() + " is already registered");
        }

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
}