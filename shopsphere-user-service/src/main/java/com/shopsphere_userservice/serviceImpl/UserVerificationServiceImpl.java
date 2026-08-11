package com.shopsphere_userservice.serviceImpl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopsphere_common_dtos.userservice.LoginRequest;
import com.shopsphere_common_dtos.userservice.UserResponse;
import com.shopsphere_userservice.repository.UserRepository;
import com.shopsphere_userservice.service.UserLoginService;
import com.shopsphere_userservice.service.UserVerficationService;


@Service
public class UserVerificationServiceImpl implements UserVerficationService {

    private static final Logger log = LoggerFactory.getLogger(UserVerificationServiceImpl.class);

    private final UserRepository userRepository;

    public UserVerificationServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public boolean checkEmail(String email) {
        log.info("Executing database check for email: {}", email);
        return userRepository.existsByEmail(email);
    }
}