package com.shopsphere_admin_service.service;

import com.shopsphere_common_dtos.admin_service.AdminLoginRequest;
import com.shopsphere_common_dtos.admin_service.AdminLoginResponse;

import jakarta.validation.Valid;

public interface AdminLoginService {

	AdminLoginResponse loginAdmin(@Valid AdminLoginRequest request);

}
