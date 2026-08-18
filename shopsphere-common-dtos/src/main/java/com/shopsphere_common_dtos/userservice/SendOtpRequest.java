package com.shopsphere_common_dtos.userservice;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
<<<<<<< HEAD

public class SendOtpRequest {

=======
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SendOtpRequest {
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc
    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    private String email;

<<<<<<< HEAD
    public SendOtpRequest() {
    }

    public SendOtpRequest(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
=======
	public SendOtpRequest(
			@NotBlank(message = "Email is required") @Email(message = "Invalid email format") String email) {
		super();
		this.email = email;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}
    
}
>>>>>>> 2a3f043fedeb4390dcb61ebbd0eec8daa80c39bc
