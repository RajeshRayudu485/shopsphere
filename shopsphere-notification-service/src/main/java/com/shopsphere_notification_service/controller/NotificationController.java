package com.shopsphere_notification_service.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.shopsphere_common_dtos.userservice.EmailRequest;
import com.shopsphere_common_dtos.userservice.PasswordResetEmailRequest;
import com.shopsphere_notification_service.service.OtpService;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private static final Logger log =
            LoggerFactory.getLogger(NotificationController.class);

    private final OtpService otpService;

    public NotificationController(OtpService otpService) {
        this.otpService = otpService;
    }

    // ============================================================
    // SEND OTP
    // ============================================================

    @PostMapping("/send-otp")
    public ResponseEntity<String> sendOtp(
            @RequestBody EmailRequest request) {

        log.info(
                "Send OTP email request received for {}",
                request.getEmail()
        );

        String response = otpService.sendOtpEmail(
                request.getEmail(),
                request.getOtp()
        );

        return ResponseEntity.ok(response);
    }

    // ============================================================
    // SEND PASSWORD RESET EMAIL
    // ============================================================

    @PostMapping("/password-reset")
    public ResponseEntity<String> sendPasswordResetEmail(
            @RequestBody PasswordResetEmailRequest request) {

        log.info(
                "Password reset email request received for {}",
                request.getEmail()
        );

        String response =
                otpService.sendPasswordResetEmail(
                        request.getEmail(),
                        request.getToken()
                );

        return ResponseEntity.ok(response);
    }
}