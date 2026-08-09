package com.shopsphere_userservice.service;

import com.shopsphere_common_dtos.userservice.UserProfileResponse;

public interface UserProfileService {

	UserProfileResponse getUserById(Long userId);

}
