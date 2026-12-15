
package app.dao.impl;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.VendorBookingNotificationDao;
import app.dto.BookingNotificationPreferenceDto;
import app.mapper.BookingNotificationPreferenceRowMapper;

@Repository
public class VendorBookingNotificationDaoImpl
        implements VendorBookingNotificationDao {

    private final JdbcTemplate jdbcTemplate;
    private final BookingNotificationPreferenceRowMapper rowMapper;

    @Value("${vendor.getBookingNotificationPreferences}")
    private String getPreferencesSql;

    @Value("${vendor.updateBookingNotificationPreferences}")
    private String updatePreferencesSql;

    public VendorBookingNotificationDaoImpl(
            JdbcTemplate jdbcTemplate,
            BookingNotificationPreferenceRowMapper rowMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.rowMapper = rowMapper;
    }

    @Override
    public BookingNotificationPreferenceDto
            getBookingNotificationPreferences(String vendorId) {

        return jdbcTemplate.query(
                getPreferencesSql,
                rs -> rs.next() ? rowMapper.mapRow(rs, 0) : null,
                vendorId
        );
    }

    @Override
    public boolean updateBookingNotificationPreferences(
            BookingNotificationPreferenceDto dto,
            String updatedBy) {

        Timestamp updatedAt = new Timestamp(System.currentTimeMillis());

        int rows = jdbcTemplate.update(
                updatePreferencesSql,
                dto.getNewBookingReceived(),
                dto.getBookingConfirmed(),
                dto.getBookingCancelled(),
                dto.getBookingRescheduled(),
                dto.getBookingReminder(),
                updatedAt,
                updatedBy,
                dto.getVendorId()
        );

        return rows > 0;
    }
}
