package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.VendorAuth;
import app.enums.AuthProvider;
import app.enums.VendorAccountStatus;
import app.enums.VendorIdProofType;
import app.enums.VendorRole;

@Component
public class VendorAuthRowMapper implements RowMapper<VendorAuth> {

    @Override
    public VendorAuth mapRow(ResultSet rs, int rowNum) throws SQLException {

        VendorAuth vendor = new VendorAuth();

        // Primary Key
        vendor.setId(rs.getLong("id"));

        // Vendor Identification
        vendor.setVendorId(rs.getString("vendor_id"));

        // Basic Details
        vendor.setUsername(rs.getString("username"));
        vendor.setEmail(rs.getString("email"));

        // Mobile Details
        vendor.setCountryCode(rs.getString("country_code"));
        vendor.setMobileNumber(rs.getString("mobile_number"));

        // Password Authentication
        vendor.setPassword(rs.getString("password"));

        // Authentication Provider
        String authProvider = rs.getString("auth_provider");
        if (authProvider != null) {
            vendor.setAuthProvider(AuthProvider.valueOf(authProvider));
        }

        // Google Authentication
        vendor.setGoogleId(rs.getString("google_id"));

        // Vendor Role
        String role = rs.getString("role");
        if (role != null) {
            vendor.setRole(VendorRole.valueOf(role));
        }

        // Account Status
        String accountStatus = rs.getString("account_status");
        if (accountStatus != null) {
            vendor.setAccountStatus(
                VendorAccountStatus.valueOf(accountStatus)
            );
        }

        // Verification Status
        vendor.setEmailVerified(rs.getBoolean("email_verified"));
        vendor.setMobileVerified(rs.getBoolean("mobile_verified"));

        // Login Security
        vendor.setFailedLoginAttempts(
            rs.getInt("failed_login_attempts")
        );

        vendor.setAccountLockedUntil(
            rs.getTimestamp("account_locked_until") != null
                ? rs.getTimestamp("account_locked_until").toLocalDateTime()
                : null
        );

        vendor.setLastLogin(
            rs.getTimestamp("last_login") != null
                ? rs.getTimestamp("last_login").toLocalDateTime()
                : null
        );

        // Business Information
        vendor.setVendorAddress(rs.getString("vendor_address"));

        String proofType = rs.getString("vendor_id_proof_type");
        if (proofType != null) {
            vendor.setVendorIdProofType(
                VendorIdProofType.valueOf(proofType)
            );
        }

        vendor.setVendorIdProofNumber(
            rs.getString("vendor_id_proof_number")
        );

        vendor.setVendorIdProofDocument(
            rs.getString("vendor_id_proof_document")
        );

        vendor.setVendorLocation(
            rs.getString("vendor_location")
        );

        // Geographic Coordinates
        vendor.setLatitude(rs.getBigDecimal("latitude"));
        vendor.setLongitude(rs.getBigDecimal("longitude"));

        // Audit Fields
        vendor.setCreatedAt(
            rs.getTimestamp("created_at").toLocalDateTime()
        );

        vendor.setUpdatedAt(
            rs.getTimestamp("updated_at") != null
                ? rs.getTimestamp("updated_at").toLocalDateTime()
                : null
        );

        return vendor;
    }
}