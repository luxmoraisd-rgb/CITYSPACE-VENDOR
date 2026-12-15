
package app.dao.impl;

import java.sql.Timestamp;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.VendorPaymentNotificationPreferenceDao;
import app.dto.VendorPaymentNotificationPreferenceDto;
import app.mapper.VendorPaymentNotificationPreferenceRowMapper;

@Repository
public class VendorPaymentNotificationPreferenceDaoImpl
        implements VendorPaymentNotificationPreferenceDao {

    private final JdbcTemplate jdbcTemplate;
    private final VendorPaymentNotificationPreferenceRowMapper rowMapper;

    @Value("${vendor.updatePaymentNotificationPreferences}")
    private String updateSql;

    @Value("${vendor.getPaymentNotificationPreferences}")
    private String getSql;

    public VendorPaymentNotificationPreferenceDaoImpl(
            JdbcTemplate jdbcTemplate,
            VendorPaymentNotificationPreferenceRowMapper rowMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.rowMapper = rowMapper;
    }

    @Override
    public boolean updatePaymentNotificationPreferences(
            VendorPaymentNotificationPreferenceDto dto,
            String updatedBy) {

        Timestamp updatedAt = new Timestamp(System.currentTimeMillis());

        int rows = jdbcTemplate.update(
                updateSql,
                dto.getPaymentReceived(),
                dto.getPaymentSuccessful(),
                dto.getPaymentFailed(),
                dto.getRefundProcessed(),
                dto.getPayoutCompleted(),
                updatedAt,
                updatedBy,
                dto.getVendorId()
        );

        return rows > 0;
    }

    @Override
    public VendorPaymentNotificationPreferenceDto
            getPaymentNotificationPreferences(String vendorId) {

        return jdbcTemplate.query(
                getSql,
                rs -> rs.next() ? rowMapper.mapRow(rs, 0) : null,
                vendorId
        );
    }
}