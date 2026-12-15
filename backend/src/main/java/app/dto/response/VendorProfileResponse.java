package app.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VendorProfileResponse {

    // Vendor basic information
    private String username;

    private String email;

    private String countryCode;

    private String mobileNumber;

    // Account information
    private String role;

    private String accountStatus;

    private boolean emailVerified;

    private boolean mobileVerified;

    private String authProvider;

    // Vendor address and location
    private String vendorAddress;

    private String vendorLocation;

    private BigDecimal latitude;

    private BigDecimal longitude;

    // Vendor identification details
    private String vendorIdProofType;

    private String vendorIdProofNumber;

    private String vendorIdProofDocument;

    // Account timestamps
    private LocalDateTime createdAt;

    private LocalDateTime lastLogin;

}