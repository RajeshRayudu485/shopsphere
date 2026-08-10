package com.shopsphere_userservice.service;

import com.shopsphere_common_dtos.userservice.UserRegisterRequest;

public interface UserRegistartionService {

	String registerUser(UserRegisterRequest request);

	void updatePassword(String email, String newPassword);

}
