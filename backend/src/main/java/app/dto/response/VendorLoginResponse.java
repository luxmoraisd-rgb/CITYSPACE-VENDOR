package app.dto.response;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VendorLoginResponse {
	
	// Vendor Details
	private String vendorId;
	
	private String username;

    private String email;

    private boolean requiresOtp;

    private String verificationId;

    private Boolean emailSent;

    private LocalDateTime resendAvailableAt;

    // JWT access token
    private String accessToken;

    // Refresh token
    private String refreshToken;

    // Token type
    private String tokenType;

    // Access token validity in seconds
    private Long expiresIn;

    // Vendor account status
    private String accountStatus;

    // Login success message
    private String message;

}