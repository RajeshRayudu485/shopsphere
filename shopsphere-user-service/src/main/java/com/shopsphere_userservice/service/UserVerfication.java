package com.shopsphere_userservice.service;

public interface UserVerfication {

	boolean checkEmail(String email);

	boolean existsByPhoneNumber(String phoneNumber);

}
