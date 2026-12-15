package app.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import app.enums.LoginStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Index;

import lombok.Data;
import lombok.ToString;

@Entity
@Table(
    name = "vendor_auth_login_history",
    indexes = {
        @Index(
            name = "idx_login_history_vendor",
            columnList = "vendor_id"
        ),
        @Index(
            name = "idx_login_history_date",
            columnList = "login_at"
        )
    }
)
@Data
@ToString(exclude = "vendorAuth")
public class VendorAuthLoginHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "history_id")
    private Long historyId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "vendor_id",
        referencedColumnName = "vendor_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_login_history_vendor")
    )
    private VendorAuth vendorAuth;

    @Enumerated(EnumType.STRING)
    @Column(name = "login_status", nullable = false, length = 20)
    private LoginStatus loginStatus;

    @Column(name = "failure_reason", length = 255)
    private String failureReason;

    @Column(name = "device_info", length = 255)
    private String deviceInfo;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @CreationTimestamp
    @Column(name = "login_at", nullable = false, updatable = false)
    private LocalDateTime loginAt;

}