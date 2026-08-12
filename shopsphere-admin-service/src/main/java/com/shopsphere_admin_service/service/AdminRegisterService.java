package com.shopsphere_admin_service.service;

import com.shopsphere_common_dtos.admin_service.AdminRegisterRequest;

import jakarta.validation.Valid;

public interface AdminRegisterService {

	boolean existsByEmail(String email);

	String registerAdmin(@Valid AdminRegisterRequest request);

	boolean existsByPhone(String phone);

}
