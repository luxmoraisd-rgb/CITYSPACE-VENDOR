package app.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import app.enums.VerificationType;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import lombok.Data;
import lombok.ToString;

@Entity
@Table(
    name = "vendor_auth_otp",
    indexes = {
        @Index(
            name = "idx_vendor_otp_lookup",
            columnList = "vendor_id, verification_type"
        )
    }
)
@Data
@ToString(exclude = {"otpHash", "vendorAuth"})
public class VendorAuthOtp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "otp_id")
    private Long otpId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "vendor_id",
        referencedColumnName = "vendor_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_vendor_otp_auth")
    )
    private VendorAuth vendorAuth;

    @Column(name = "otp_hash", nullable = false, length = 255)
    private String otpHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_type", nullable = false, length = 20)
    private VerificationType verificationType;
    
    @Column(name = "verification_id", length = 100, nullable = false, unique = true)
    private String verificationId;

    @Column(name = "destination", nullable = false, length = 254)
    private String destination;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "attempts", nullable = false)
    private Integer attempts;

    @Column(name = "max_attempts", nullable = false)
    private Integer maxAttempts;

    @Column(name = "is_consumed", nullable = false)
    private Boolean isConsumed;

    @Column(name = "last_sent_at", nullable = false)
    private LocalDateTime lastSentAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void initializeDefaults() {

        if (attempts == null) {
            attempts = 0;
        }

        if (maxAttempts == null) {
            maxAttempts = 5;
        }

        if (isConsumed == null) {
            isConsumed = false;
        }

        if (lastSentAt == null) {
            lastSentAt = LocalDateTime.now();
        }
    }
}