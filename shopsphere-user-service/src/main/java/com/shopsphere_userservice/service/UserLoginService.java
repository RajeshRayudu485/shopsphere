package com.shopsphere_userservice.service;

import com.shopsphere_common_dtos.userservice.LoginRequest;
import com.shopsphere_common_dtos.userservice.UserResponse;

import jakarta.validation.Valid;

public interface UserLoginService {

	UserResponse login(@Valid LoginRequest request);

}
