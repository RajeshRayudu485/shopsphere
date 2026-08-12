package com.shopsphere_admin_service.serviceImpl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.shopsphere_admin_service.entity.Admin;
import com.shopsphere_admin_service.exception.AdminEmailAlreadyExistsException;
import com.shopsphere_admin_service.exception.AdminPhoneAlreadyExistsException;
import com.shopsphere_admin_service.repository.AdminRepository;
import com.shopsphere_admin_service.service.AdminRegisterService;
import com.shopsphere_common_dtos.admin_service.AdminRegisterRequest;

@Service
public class AdminRegisterServiceImpl implements AdminRegisterService {

	private static final Logger log = LoggerFactory.getLogger(AdminRegisterServiceImpl.class);

	private final AdminRepository adminRepository;
	private final PasswordEncoder passwordEncoder;

	public AdminRegisterServiceImpl(AdminRepository adminRepository, PasswordEncoder passwordEncoder) {

		this.adminRepository = adminRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public boolean existsByEmail(String email) {

		log.info("Checking whether admin email exists. email={}", email);

		boolean exists = adminRepository.existsByEmail(email);

		log.info("Admin email existence check completed. email={}, exists={}", email, exists);

		return exists;
	}

	@Override
	public String registerAdmin(AdminRegisterRequest request) {

		log.info("Starting admin registration. email={}, phone={}", request.getEmail(), request.getPhone());

		// 1. Check duplicate email
		if (adminRepository.existsByEmail(request.getEmail())) {

			log.warn("Admin registration failed. Email already exists. email={}", request.getEmail());

			throw new AdminEmailAlreadyExistsException("Admin email " + request.getEmail() + " is already registered");
		}

		// 2. Check duplicate phone
		if (adminRepository.existsByPhone(request.getPhone())) {

			log.warn("Admin registration failed. Phone already exists. phone={}", request.getPhone());

			throw new AdminPhoneAlreadyExistsException(
					"Admin phone number " + request.getPhone() + " is already registered");
		}

		// 3. Create Admin entity
		Admin admin = new Admin();

		admin.setName(request.getName());
		admin.setEmail(request.getEmail());

		// Encrypt password
		admin.setPassword(passwordEncoder.encode(request.getPassword()));

		admin.setPhone(request.getPhone());

		// role, status, createdAt and updatedAt
		// are handled by @PrePersist

		adminRepository.save(admin);

		log.info("Admin registered successfully. email={}", request.getEmail());

		return "Admin registered successfully";
	}

	@Override
	public boolean existsByPhone(String phone) {
		log.info("Checking whether admin phone Number exists. Phone number={}", phone);

		boolean exists = adminRepository.existsByPhone(phone);

		log.info("Admin phone number existence check completed. phone number={}, exists={}", phone, exists);

		return exists;
	}
}