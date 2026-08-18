package com.shopsphere_userservice.serviceImpl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopsphere_common_dtos.userservice.LoginRequest;
import com.shopsphere_common_dtos.userservice.UserResponse;
import com.shopsphere_userservice.entity.User;
import com.shopsphere_userservice.repository.UserRepository;
import com.shopsphere_userservice.service.UserLoginService;

@Service
<<<<<<< HEAD
public class UserLoginServiceImpl  implements UserLoginService {
=======
public class UserLoginServiceImpl implements UserLoginService {
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc

    private static final Logger log = LoggerFactory.getLogger(UserLoginServiceImpl.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserLoginServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse login(LoginRequest request) {
        log.info("Authenticating user credentials for email: {}", request.getEmail());

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.warn("Password mismatch for email: {}", request.getEmail());
            throw new BadCredentialsException("Invalid email or password");
        }

        log.info("User authenticated successfully. ID: {}, Role: {}", user.getId(), user.getRole());

        return new UserResponse(user.getId(), user.getEmail(), user.getRole());
    }
}