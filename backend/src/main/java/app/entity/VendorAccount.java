package app.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "vendor_accounts",
        uniqueConstraints = {
            @UniqueConstraint(name = "uk_vendor_accounts_email", columnNames = "email"),
            @UniqueConstraint(name = "uk_vendor_accounts_username", columnNames = "username")
        })
public class VendorAccount {

    @Id
    @Column(length = 40, nullable = false)
    private String id;

    @Column(length = 30, nullable = false)
    private String username;

    @Column(length = 254, nullable = false)
    private String email;

    @Column(name = "password_hash", length = 100, nullable = false)
    private String passwordHash;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected VendorAccount() {
    }

    public VendorAccount(String id, String username, String email, String passwordHash) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.createdAt = Instant.now();
    }

    public String getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}
