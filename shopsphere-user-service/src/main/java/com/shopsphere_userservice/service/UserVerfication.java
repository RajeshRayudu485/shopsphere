package com.shopsphere_userservice.service;

import com.shopsphere_common_dtos.userservice.UserResponse;

public interface UserVerfication {

	boolean checkEmail(String email);

	boolean existsByPhoneNumber(String phoneNumber);

	UserResponse getUserById(Long userId);

}
