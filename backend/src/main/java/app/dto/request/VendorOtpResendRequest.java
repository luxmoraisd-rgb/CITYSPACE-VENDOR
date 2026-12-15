package app.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class VendorOtpResendRequest {

    // Backend-generated verification reference
    @NotBlank(message = "Verification ID is required")
    @Size(max = 100, message = "Verification ID cannot exceed 100 characters")
    private String verificationId;
}