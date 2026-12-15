package app.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class VendorOtpVerificationRequest {

    // Backend-generated verification reference
	@NotBlank(message = "Verification ID is required")
	@Size(max = 100, message = "Verification ID cannot exceed 100 characters")
	private String verificationId;
    // Six-digit OTP
    @NotBlank(message = "OTP is required")
    @Pattern(
        regexp = "^[0-9]{6}$",
        message = "OTP must contain exactly 6 digits"
    )
    private String otp;
}