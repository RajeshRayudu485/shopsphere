package com.shopsphere_userservice.service;

<<<<<<< HEAD:shopsphere-user-service/src/main/java/com/shopsphere_userservice/service/UserVerfication.java
import com.shopsphere_common_dtos.userservice.UserResponse;

public interface UserVerfication {
=======
public interface UserVerficationService {
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc:shopsphere-user-service/src/main/java/com/shopsphere_userservice/service/UserVerficationService.java

	boolean checkEmail(String email);

	boolean existsByPhoneNumber(String phoneNumber);

	UserResponse getUserById(Long userId);

}
