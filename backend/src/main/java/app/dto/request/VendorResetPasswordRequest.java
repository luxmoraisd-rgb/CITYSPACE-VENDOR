package app.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class VendorResetPasswordRequest {

    @Size(max = 500, message = "Reset token cannot exceed 500 characters")
    private String resetToken;

    private String otp;

    private String email;

    // New password
    @NotBlank(message = "New password is required")
    @Size(
        min = 8,
        max = 22,
        message = "Password must contain 8 to 22 characters"
    )
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&#^~_\\-+=()\\[\\]{}|\\\\:;\"'<>,.?/])[A-Za-z\\d@$!%*?&#^~_\\-+=()\\[\\]{}|\\\\:;\"'<>,.?/]{8,22}$",
        message = "Password must contain uppercase, lowercase, number and special character"
    )
    private String newPassword;

    // Confirm new password
    @NotBlank(message = "Confirm password is required")
    private String confirmPassword;

    public String getResetToken() {
        if (resetToken != null && !resetToken.isBlank()) {
            return resetToken;
        }
        return otp;
    }
}
