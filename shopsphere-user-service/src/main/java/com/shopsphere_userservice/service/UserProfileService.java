package com.shopsphere_userservice.service;

import com.shopsphere_common_dtos.userservice.UserProfileResponse;
import com.shopsphere_common_dtos.userservice.UserProfileUpdateRequest;

public interface UserProfileService {

	UserProfileResponse getUserById(Long userId);

	UserProfileResponse patchUserProfile(Long userId, UserProfileUpdateRequest request);

	UserProfileResponse updateUserProfile(Long userId, UserProfileUpdateRequest request);

}
