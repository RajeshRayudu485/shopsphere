package com.shopsphere_userservice.controller;

<<<<<<< HEAD
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shopsphere_common_dtos.userservice.UserResponse;
import com.shopsphere_userservice.service.UserVerfication;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

=======
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
<<<<<<< HEAD
import org.springframework.web.bind.annotation.PathVariable;
=======
import org.springframework.web.bind.annotation.RequestMapping;
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.shopsphere_userservice.service.UserVerficationService;


@RestController
@RequestMapping("/api/v1/users")
public class UserVerificationController {

    private static final Logger log = LoggerFactory.getLogger(UserVerificationController.class);

    private final UserVerficationService userVerificationService;

    public UserVerificationController(UserVerficationService userVerificationService) {
        this.userVerificationService = userVerificationService;
    }

<<<<<<< HEAD
		@GetMapping("/check-email")
	    public ResponseEntity<Boolean> checkEmail(
	            @RequestParam String email) {

	        System.out.println("CHECK EMAIL API HIT");

	        boolean exists = userVerificationService.checkEmail(email);

	        System.out.println("RETURNING : " + exists);

	        return ResponseEntity.ok(exists);
	    }
		@GetMapping("/check-mobile")
		public ResponseEntity<Boolean> checkMobile(
		        @RequestParam String phoneNumber) {

		    return ResponseEntity.ok(
		    		userVerificationService.existsByPhoneNumber(phoneNumber)
		    );
		}
		@GetMapping("/exists/{userId}")
		public ResponseEntity<UserResponse> userExists(@PathVariable Long userId) {

		    logger.info("Checking user. userId={}", userId);

		    UserResponse userResponse = userVerificationService.getUserById(userId);

		    if (userResponse == null) {

		        logger.warn("User not found. userId={}", userId);

		        return ResponseEntity.notFound().build();
		    }

		    logger.info("User found successfully. userId={}", userId);

		    return ResponseEntity.ok(userResponse);
		}

}
=======
    @GetMapping("/check-email")
    public ResponseEntity<Boolean> checkEmail(@RequestParam String email) {
        log.info("User Service API: Checking email existence for {}", email);
        boolean exists = userVerificationService.checkEmail(email);
        return ResponseEntity.ok(exists);
    }
}
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc
