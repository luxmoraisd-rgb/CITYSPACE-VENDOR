package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.VendorAuth;
import app.entity.VendorAuthLoginHistory;
import app.enums.LoginStatus;

@Component
public class VendorAuthLoginHistoryRowMapper
        implements RowMapper<VendorAuthLoginHistory> {

    @Override
    public VendorAuthLoginHistory mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        VendorAuthLoginHistory history = new VendorAuthLoginHistory();

        history.setHistoryId(rs.getLong("history_id"));

        // Map vendor foreign-key reference
        VendorAuth vendorAuth = new VendorAuth();
        vendorAuth.setVendorId(rs.getString("vendor_id"));
        history.setVendorAuth(vendorAuth);

        // Login status
        String loginStatus = rs.getString("login_status");

        if (loginStatus != null) {
            history.setLoginStatus(LoginStatus.valueOf(loginStatus));
        }

        history.setFailureReason(rs.getString("failure_reason"));

        history.setDeviceInfo(rs.getString("device_info"));

        history.setIpAddress(rs.getString("ip_address"));

        history.setLoginAt(
            rs.getTimestamp("login_at").toLocalDateTime()
        );

        return history;
    }
}