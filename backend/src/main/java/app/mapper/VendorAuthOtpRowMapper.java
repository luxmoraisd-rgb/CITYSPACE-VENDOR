package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.VendorAuth;
import app.entity.VendorAuthOtp;
import app.enums.VerificationType;

@Component
public class VendorAuthOtpRowMapper implements RowMapper<VendorAuthOtp> {

    @Override
    public VendorAuthOtp mapRow(ResultSet rs, int rowNum) throws SQLException {

        VendorAuthOtp otp = new VendorAuthOtp();

        // OTP ID
        otp.setOtpId(rs.getLong("otp_id"));

        // Vendor foreign-key reference
        VendorAuth vendorAuth = new VendorAuth();
        vendorAuth.setVendorId(rs.getString("vendor_id"));
        otp.setVendorAuth(vendorAuth);

        // Verification ID
        otp.setVerificationId(rs.getString("verification_id"));

        // OTP hash
        otp.setOtpHash(rs.getString("otp_hash"));

        // Verification type
        String verificationType = rs.getString("verification_type");

        if (verificationType != null) {
            otp.setVerificationType(
                    VerificationType.valueOf(verificationType)
            );
        }

        // Destination
        otp.setDestination(rs.getString("destination"));

        // Expiry timestamp
        Timestamp expiresAt = rs.getTimestamp("expires_at");

        if (expiresAt != null) {
            otp.setExpiresAt(expiresAt.toLocalDateTime());
        }

        // Attempts
        otp.setAttempts(rs.getInt("attempts"));

        // Maximum attempts
        otp.setMaxAttempts(rs.getInt("max_attempts"));

        // Consumed status
        otp.setIsConsumed(rs.getBoolean("is_consumed"));

        // Last sent timestamp
        Timestamp lastSentAt = rs.getTimestamp("last_sent_at");

        if (lastSentAt != null) {
            otp.setLastSentAt(lastSentAt.toLocalDateTime());
        }

        // Created timestamp
        Timestamp createdAt = rs.getTimestamp("created_at");

        if (createdAt != null) {
            otp.setCreatedAt(createdAt.toLocalDateTime());
        }

        return otp;
    }
}