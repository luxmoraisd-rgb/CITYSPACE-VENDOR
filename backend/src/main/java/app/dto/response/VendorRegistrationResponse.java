package app.dto.response;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VendorRegistrationResponse {

    @JsonIgnore
    private String vendorId;

    private String verificationId;

    private String username;

    private String email;

    private String accountStatus;

    private boolean emailVerified;

    private boolean emailSent;

    private String message;

    private LocalDateTime createdAt;
}