package com.shopsphere_userservice.service;

import org.springframework.http.ResponseEntity;

import com.shopsphere_common_dtos.userservice.LoginRequest;
import com.shopsphere_common_dtos.userservice.UserResponse;
import com.shopsphere_userservice.entity.User;

public interface UserLoginService {

	UserResponse login(LoginRequest request);

}
