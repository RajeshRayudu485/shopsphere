package com.shopsphere_notification_service.helper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;


@Service
public class EmailService {

    private static final Logger log =
            LoggerFactory.getLogger(EmailService.class);


    private final JavaMailSender mailSender;


    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }


    public void sendOtpEmail(String email, String otp, String string) {

        log.info("Sending OTP email to: {}", email);


        SimpleMailMessage message =
                new SimpleMailMessage();

        message.setTo(email);
        message.setSubject("OTP Verification");
        message.setText(
                "Your OTP is: " + otp +
                "\nOTP is valid for 5 minutes."
        );


        mailSender.send(message);


        log.info("OTP email sent successfully to: {}", email);
    }
}
