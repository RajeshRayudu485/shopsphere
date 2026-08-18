package com.shopsphere_userservice.service;

<<<<<<< HEAD
import com.shopsphere_common_dtos.userservice.LoginRequest;
import com.shopsphere_common_dtos.userservice.UserResponse;

import jakarta.validation.Valid;

public interface UserLoginService {

	UserResponse login(@Valid LoginRequest request);
=======
import org.springframework.http.ResponseEntity;

import com.shopsphere_common_dtos.userservice.LoginRequest;
import com.shopsphere_common_dtos.userservice.UserResponse;
import com.shopsphere_userservice.entity.User;

public interface UserLoginService {

	UserResponse login(LoginRequest request);
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc

}
