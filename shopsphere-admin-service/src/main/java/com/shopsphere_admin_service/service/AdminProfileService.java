	package com.shopsphere_admin_service.service;

import com.shopsphere_common_dtos.admin_service.AdminProfileResponse;
import com.shopsphere_common_dtos.admin_service.AdminProfileUpdateRequest;

public interface AdminProfileService {

	AdminProfileResponse getAdminById(Long adminId);

	AdminProfileResponse updateAdminProfile(Long adminId, AdminProfileUpdateRequest request);

	AdminProfileResponse patchAdminProfile(Long adminId, AdminProfileUpdateRequest request);

	
	}
