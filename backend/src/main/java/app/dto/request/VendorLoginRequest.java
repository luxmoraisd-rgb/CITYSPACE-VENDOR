package app.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class VendorLoginRequest {

    // Email or Username
    @NotBlank(message = "Email or username is required")
    @Size(max = 254, message = "Email or username cannot exceed 254 characters")
    private String loginId;


    // Password
    @NotBlank(message = "Password is required")
    @Size(
        min = 8,
        max = 22,
        message = "Password must contain 8 to 22 characters"
    )
    private String password;

}