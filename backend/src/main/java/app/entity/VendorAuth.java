package app.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;


import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import app.enums.AuthProvider;
import app.enums.VendorAccountStatus;
import app.enums.VendorIdProofType;
import app.enums.VendorRole;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;

import jakarta.persistence.Table;

import lombok.Data;
import lombok.ToString;

@Entity
@Table(
    name = "vendor_auth",
    indexes = {
        @Index(name = "idx_vendor_email", columnList = "email"),
        @Index(name = "idx_vendor_status", columnList = "account_status")
    }
)
@Data
@ToString(exclude = {"password", "googleId"})
public class VendorAuth {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Long id;

    // Primary Key

    
    @Column(
        name = "vendor_id",
        length = 36,
        nullable = false,
        updatable = false,
        unique = true
    )
    private String vendorId;


    // Vendor Basic Details

    @Column(
        name = "username",
        length = 50,
        nullable = false,
        unique = true
    )
    private String username;

    @Column(
        name = "email",
        length = 254,
        nullable = false,
        unique = true
    )
    private String email;


    // Future Mobile Verification Support

    @Column(name = "country_code", length = 5)
    private String countryCode;

    @Column(
        name = "mobile_number",
        length = 20,
        unique = true
    )
    private String mobileNumber;


    // Password Authentication

    @Column(name = "password", length = 255)
    private String password;


    // Authentication Provider

    @Enumerated(EnumType.STRING)
    @Column(
        name = "auth_provider",
        length = 20,
        nullable = false
    )
    private AuthProvider authProvider = AuthProvider.LOCAL;


    // Google Authentication

    @Column(
        name = "google_id",
        length = 255,
        unique = true
    )
    private String googleId;


    // Vendor Role

    @Enumerated(EnumType.STRING)
    @Column(
        name = "role",
        length = 30,
        nullable = false
    )
    private VendorRole role = VendorRole.VENDOR;


    // Account Status

    @Enumerated(EnumType.STRING)
    @Column(
        name = "account_status",
        length = 30,
        nullable = false
    )
    private VendorAccountStatus accountStatus =
            VendorAccountStatus.PENDING_VERIFICATION;


    // Verification Status

    @Column(name = "email_verified", nullable = false)
    private boolean emailVerified = false;

    @Column(name = "mobile_verified", nullable = false)
    private boolean mobileVerified = false;


    // Login Security

    @Column(name = "failed_login_attempts", nullable = false)
    private Integer failedLoginAttempts = 0;

    @Column(name = "account_locked_until")
    private LocalDateTime accountLockedUntil;

    @Column(name = "last_login")
    private LocalDateTime lastLogin;
    
    @Column(name = "vendor_address", length = 500)
    private String vendorAddress;

    @Enumerated(EnumType.STRING)
    @Column(name = "vendor_id_proof_type", length = 30)
    private VendorIdProofType vendorIdProofType;

    @Column(name = "vendor_id_proof_number", length = 100)
    private String vendorIdProofNumber;

    @Column(name = "vendor_id_proof_document", length = 500)
    private String vendorIdProofDocument;

    @Column(name = "vendor_location", length = 255)
    private String vendorLocation;

    @Column(name = "latitude", precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(name = "longitude", precision = 10, scale = 7)
    private BigDecimal longitude;


    // Audit Fields

    @CreationTimestamp
    @Column(
        name = "created_at",
        nullable = false,
        updatable = false
    )
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;


}