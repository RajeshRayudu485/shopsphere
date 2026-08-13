package com.shopsphere_admin_service.serviceImpl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.shopsphere_admin_service.entity.Admin;
import com.shopsphere_admin_service.exception.InvalidCredentialsException;
import com.shopsphere_admin_service.repository.AdminRepository;
import com.shopsphere_admin_service.service.AdminLoginService;
import com.shopsphere_common_dtos.admin_service.AdminLoginRequest;
import com.shopsphere_common_dtos.admin_service.AdminLoginResponse;

import jakarta.validation.Valid;

@Service
public class AdminLoginServiceImpl implements AdminLoginService {

	private static final Logger log = LoggerFactory.getLogger(AdminLoginServiceImpl.class);

	private final AdminRepository adminRepository;
	private final PasswordEncoder passwordEncoder;

	public AdminLoginServiceImpl(AdminRepository adminRepository, PasswordEncoder passwordEncoder) {

		this.adminRepository = adminRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	public AdminLoginResponse loginAdmin(@Valid AdminLoginRequest request) {

		log.info("========================================");
		log.info("ADMIN LOGIN SERVICE STARTED. email={}", request.getEmail());

		// ========================================================
		// FIND ADMIN
		// ========================================================

		log.info("Searching admin by email. email={}", request.getEmail());

		Admin admin = adminRepository.findByEmail(request.getEmail()).orElse(null);

		if (admin == null) {

			log.warn("Admin not found. Login rejected. email={}", request.getEmail());

			throw new InvalidCredentialsException("Invalid username or password");
		}

		log.info("Admin found. adminId={}", admin.getId());

		// ========================================================
		// VALIDATE PASSWORD
		// ========================================================

		log.info("Validating admin password. adminId={}", admin.getId());

		if (!passwordEncoder.matches(request.getPassword(), admin.getPassword())) {

			log.warn("Invalid password. Login rejected. adminId={}", admin.getId());

			throw new InvalidCredentialsException("Invalid username or password");
		}

		log.info("Admin credentials validated successfully. adminId={}", admin.getId());

		// ========================================================
		// CREATE LOGIN RESPONSE
		// ========================================================

		AdminLoginResponse response = new AdminLoginResponse(admin.getId(), admin.getName(), admin.getEmail(),
				admin.getPhone(), admin.getRole());

		log.info("Admin login successful. adminId={}, email={}, role={}", admin.getId(), admin.getEmail(),
				admin.getRole());

		log.info("ADMIN LOGIN SERVICE COMPLETED");
		log.info("========================================");

		return response;
	}
}