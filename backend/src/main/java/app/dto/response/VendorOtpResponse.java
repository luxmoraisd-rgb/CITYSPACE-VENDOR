package app.dto.response;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VendorOtpResponse {

    // Backend-generated verification reference
    private String verificationId;

    private String vendorId;

    // OTP verification type (EMAIL or MOBILE)
    private String verificationType;

    // Masked destination (email or mobile number)
    private String destination;

    // OTP expiry time
    private LocalDateTime expiresAt;

    // OTP resend availability time
    private LocalDateTime resendAvailableAt;

    // Operation status message
    private String message;

    private boolean emailSent;

}