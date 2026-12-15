package app.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class VendorGoogleLoginRequest {

    // Google ID token received from Google Sign-In
    @NotBlank(message = "Google ID token is required")
    @Size(max = 5000, message = "Google ID token cannot exceed 5000 characters")
    private String idToken;

}