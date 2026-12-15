package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.VendorAuth;
import app.entity.VendorAuthPasswordReset;

@Component
public class VendorAuthPasswordResetRowMapper
        implements RowMapper<VendorAuthPasswordReset> {

    @Override
    public VendorAuthPasswordReset mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        VendorAuthPasswordReset reset = new VendorAuthPasswordReset();

        reset.setResetId(rs.getLong("reset_id"));

        // Map vendor foreign-key reference
        VendorAuth vendorAuth = new VendorAuth();
        vendorAuth.setVendorId(rs.getString("vendor_id"));
        reset.setVendorAuth(vendorAuth);

        reset.setTokenHash(rs.getString("token_hash"));

        reset.setExpiresAt(
            rs.getTimestamp("expires_at").toLocalDateTime()
        );

        reset.setIsUsed(rs.getBoolean("is_used"));

        reset.setCreatedAt(
            rs.getTimestamp("created_at").toLocalDateTime()
        );

        reset.setUsedAt(
            rs.getTimestamp("used_at") != null
                ? rs.getTimestamp("used_at").toLocalDateTime()
                : null
        );

        return reset;
    }
}