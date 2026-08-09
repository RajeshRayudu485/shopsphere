package com.shopsphere_userservice.serviceImpl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.shopsphere_userservice.repository.UserRepository;
import com.shopsphere_userservice.service.UserVerfication;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class UserVerficationImpl implements UserVerfication{
	
	private static final Logger logger = LoggerFactory.getLogger(UserVerficationImpl.class);
	
	private final UserRepository userRepository;

	public UserVerficationImpl(UserRepository userRepository) {
		super();
		this.userRepository = userRepository;
	}


	@Override
	public boolean checkEmail(String email) {
	    logger.info("Checking email exists: {}", email);

	    boolean exists = userRepository.existsByEmail(email);

	    logger.info("Email exists: {}", exists);
	    return exists;
	}


	@Override
	public boolean existsByPhoneNumber(String phoneNumber) {
		logger.info("Checking email exists: {}", phoneNumber);

	    boolean exists = userRepository.existsByPhoneNumber(phoneNumber);

	    logger.info("Email exists: {}", exists);
	    return exists;
	}

}
