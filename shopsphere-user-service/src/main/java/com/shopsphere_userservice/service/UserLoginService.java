package com.shopsphere_userservice.service;

import com.shopsphere_common_dtos.userservice.LoginRequest;
import com.shopsphere_common_dtos.userservice.UserResponse;

public interface UserLoginService {

    UserResponse login(LoginRequest request);
}