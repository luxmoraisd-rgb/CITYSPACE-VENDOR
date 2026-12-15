package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.VendorAuth;
import app.entity.VendorAuthRefreshToken;

@Component
public class VendorAuthRefreshTokenRowMapper
        implements RowMapper<VendorAuthRefreshToken> {

    @Override
    public VendorAuthRefreshToken mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        VendorAuthRefreshToken token = new VendorAuthRefreshToken();

        token.setTokenId(rs.getLong("token_id"));

        // Map vendor foreign-key reference
        VendorAuth vendorAuth = new VendorAuth();
        vendorAuth.setVendorId(rs.getString("vendor_id"));
        token.setVendorAuth(vendorAuth);

        token.setTokenHash(rs.getString("token_hash"));

        token.setExpiresAt(
            rs.getTimestamp("expires_at").toLocalDateTime()
        );

        token.setIsRevoked(rs.getBoolean("is_revoked"));

        token.setCreatedAt(
            rs.getTimestamp("created_at").toLocalDateTime()
        );

        token.setRevokedAt(
            rs.getTimestamp("revoked_at") != null
                ? rs.getTimestamp("revoked_at").toLocalDateTime()
                : null
        );

        token.setDeviceInfo(rs.getString("device_info"));

        token.setIpAddress(rs.getString("ip_address"));

        return token;
    }
}