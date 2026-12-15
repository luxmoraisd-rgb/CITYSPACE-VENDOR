package app.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class VendorRefreshTokenRequest {

    // Refresh token issued during successful login
    @NotBlank(message = "Refresh token is required")
    @Size(max = 1000, message = "Refresh token cannot exceed 1000 characters")
    private String refreshToken;

}