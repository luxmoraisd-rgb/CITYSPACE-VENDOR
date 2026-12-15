
package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.ActivityBookingDao;
import app.dto.ActivityBookingResponse;
import app.mapper.ActivityBookingMapper;

@Repository
public class ActivityBookingDaoImpl implements ActivityBookingDao {

    private final JdbcTemplate jdbcTemplate;
    private final ActivityBookingMapper activityBookingMapper;

    @Value("${activity.bookings.get.all}")
    private String getAllBookingsSql;

    @Value("${activity.bookings.get.by.activity}")
    private String getBookingsByActivityIdSql;

    @Value("${activity.bookings.get.by.vendor}")
    private String getBookingsByVendorIdSql;

    public ActivityBookingDaoImpl(
            JdbcTemplate jdbcTemplate,
            ActivityBookingMapper activityBookingMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.activityBookingMapper = activityBookingMapper;
    }

    @Override
    public List<ActivityBookingResponse> getAllBookings() {

        return jdbcTemplate.query(
                getAllBookingsSql,
                activityBookingMapper
        );
    }

    @Override
    public List<ActivityBookingResponse> getBookingsByActivityId(
            String activityId) {

        return jdbcTemplate.query(
                getBookingsByActivityIdSql,
                activityBookingMapper,
                activityId,
                activityId
        );
    }

    @Override
    public List<ActivityBookingResponse> getBookingsByVendorId(
            String vendorId) {

        return jdbcTemplate.query(
                getBookingsByVendorIdSql,
                activityBookingMapper,
                vendorId,
                vendorId,
                vendorId
        );
    }
}
