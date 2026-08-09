package com.shopsphere_common_dtos.userservice;

public class VerifyOtpResponse {

    private String verificationToken;
    private String message;

    public VerifyOtpResponse() {
    }

    public VerifyOtpResponse(String verificationToken, String message) {
        this.verificationToken = verificationToken;
        this.message = message;
    }

    public String getVerificationToken() {
        return verificationToken;
    }

    public void setVerificationToken(String verificationToken) {
        this.verificationToken = verificationToken;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}

