package app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record VendorLoginRequest(
        @NotBlank @Email String email,
        @NotBlank String password) {
}
