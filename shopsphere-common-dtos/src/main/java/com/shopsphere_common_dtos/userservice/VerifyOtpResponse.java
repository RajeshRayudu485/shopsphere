package com.shopsphere_common_dtos.userservice;

<<<<<<< HEAD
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

=======
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VerifyOtpResponse {
    private String verificationToken;
    private String message;
	public VerifyOtpResponse(String verificationToken, String message) {
		super();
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
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc
