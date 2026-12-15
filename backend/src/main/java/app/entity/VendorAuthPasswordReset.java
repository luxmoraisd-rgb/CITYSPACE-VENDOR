package app.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Index;

import lombok.Data;
import lombok.ToString;

@Entity
@Table(
    name = "vendor_auth_password_reset",
    indexes = {
        @Index(
            name = "idx_password_reset_vendor",
            columnList = "vendor_id"
        )
    }
)
@Data
@ToString(exclude = {"tokenHash", "vendorAuth"})
public class VendorAuthPasswordReset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reset_id")
    private Long resetId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "vendor_id",
        referencedColumnName = "vendor_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_password_reset_vendor")
    )
    private VendorAuth vendorAuth;

    @Column(name = "token_hash", nullable = false, unique = true, length = 255)
    private String tokenHash;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "is_used", nullable = false)
    private Boolean isUsed;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "used_at")
    private LocalDateTime usedAt;

    @PrePersist
    public void initializeDefaults() {

        if (isUsed == null) {
            isUsed = false;
        }
    }
}