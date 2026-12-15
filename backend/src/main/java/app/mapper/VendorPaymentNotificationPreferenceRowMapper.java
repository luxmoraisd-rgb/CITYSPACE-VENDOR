
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.VendorPaymentNotificationPreferenceDto;

@Component
public class VendorPaymentNotificationPreferenceRowMapper
        implements RowMapper<VendorPaymentNotificationPreferenceDto> {

    @Override
    public VendorPaymentNotificationPreferenceDto mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        VendorPaymentNotificationPreferenceDto dto =
                new VendorPaymentNotificationPreferenceDto();

        dto.setVendorId(rs.getString("vendor_id"));
        dto.setPaymentReceived(rs.getString("payment_received"));
        dto.setPaymentSuccessful(rs.getString("payment_successful"));
        dto.setPaymentFailed(rs.getString("payment_failed"));
        dto.setRefundProcessed(rs.getString("refund_processed"));
        dto.setPayoutCompleted(rs.getString("payout_completed"));

        return dto;
    }
}
