package com.shopsphere_admin_service.serviceImpl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.shopsphere_admin_service.entity.Admin;
import com.shopsphere_admin_service.repository.AdminRepository;
import com.shopsphere_admin_service.service.AdminProfileService;
import com.shopsphere_common_dtos.admin_service.AdminProfileResponse;
import com.shopsphere_common_dtos.admin_service.AdminProfileUpdateRequest;

@Service
public class AdminProfileServiceImpl implements AdminProfileService {

	private static final Logger logger = LoggerFactory.getLogger(AdminProfileServiceImpl.class);

	private final AdminRepository adminRepository;

	public AdminProfileServiceImpl(AdminRepository adminRepository) {
		this.adminRepository = adminRepository;
	}

	// ============================================================
	// GET ADMIN PROFILE
	// ============================================================

	@Override
	public AdminProfileResponse getAdminById(Long adminId) {

		logger.info("Fetching admin profile. adminId={}", adminId);

		try {

			Admin admin = adminRepository.findById(adminId)
					.orElseThrow(() -> new RuntimeException("Admin not found with id: " + adminId));

			logger.info("Admin found successfully. adminId={}", adminId);

			AdminProfileResponse response = mapToResponse(admin);

			logger.debug("Admin profile response: {}", response);

			return response;

		} catch (Exception e) {

			logger.error("Failed to fetch admin profile. adminId={}", adminId, e);

			throw e;
		}
	}

	// ============================================================
	// PUT ADMIN PROFILE
	// ============================================================

	@Override
	public AdminProfileResponse updateAdminProfile(Long adminId, AdminProfileUpdateRequest request) {

		logger.info("Updating admin profile using PUT. adminId={}", adminId);

		try {

			Admin admin = adminRepository.findById(adminId)
					.orElseThrow(() -> new RuntimeException("Admin not found with id: " + adminId));

			logger.info("Admin found. Updating profile fields. adminId={}", adminId);

			admin.setName(request.getName());
			admin.setEmail(request.getEmail());
			admin.setPhone(request.getPhone());

			Admin updatedAdmin = adminRepository.save(admin);

			logger.info("Admin profile updated successfully using PUT. adminId={}", adminId);

			AdminProfileResponse response = mapToResponse(updatedAdmin);

			logger.debug("Updated admin profile response: {}", response);

			return response;

		} catch (Exception e) {

			logger.error("Failed to update admin profile using PUT. adminId={}", adminId, e);

			throw e;
		}
	}

	// ============================================================
	// PATCH ADMIN PROFILE
	// ============================================================

	@Override
	public AdminProfileResponse patchAdminProfile(Long adminId, AdminProfileUpdateRequest request) {

		logger.info("Partially updating admin profile using PATCH. adminId={}", adminId);

		try {

			Admin admin = adminRepository.findById(adminId)
					.orElseThrow(() -> new RuntimeException("Admin not found with id: " + adminId));

			logger.info("Admin found. Applying partial profile update. adminId={}", adminId);

			if (request.getName() != null && !request.getName().isBlank()) {

				logger.debug("Updating admin name. adminId={}", adminId);

				admin.setName(request.getName());
			}

			if (request.getEmail() != null && !request.getEmail().isBlank()) {

				logger.debug("Updating admin email. adminId={}", adminId);

				admin.setEmail(request.getEmail());
			}

			if (request.getPhone() != null && !request.getPhone().isBlank()) {

				logger.debug("Updating admin phone. adminId={}", adminId);

				admin.setPhone(request.getPhone());
			}

			Admin updatedAdmin = adminRepository.save(admin);

			logger.info("Admin profile partially updated successfully. adminId={}", adminId);

			AdminProfileResponse response = mapToResponse(updatedAdmin);

			logger.debug("Patched admin profile response: {}", response);

			return response;

		} catch (Exception e) {

			logger.error("Failed to partially update admin profile. adminId={}", adminId, e);

			throw e;
		}
	}

	// ============================================================
	// MAP ADMIN ENTITY TO RESPONSE DTO
	// ============================================================

	private AdminProfileResponse mapToResponse(Admin admin) {

		return new AdminProfileResponse(admin.getId(), admin.getName(), admin.getEmail(), admin.getPhone());
	}
}