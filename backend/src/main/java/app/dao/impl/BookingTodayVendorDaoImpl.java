
package app.dao.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.BookingTodayVendorDao;
import app.dto.BookingTodayDto;
import app.mapper.BookingTodayRowMapper;

@Repository
@PropertySource("classpath:sql.properties")
public class BookingTodayVendorDaoImpl
        implements BookingTodayVendorDao {

    private final JdbcTemplate jdbcTemplate;

    private final BookingTodayRowMapper rowMapper;

    @Value("${booking.getTodayBookingsByVendor}")
    private String getTodayBookingsByVendor;

    public BookingTodayVendorDaoImpl(
            JdbcTemplate jdbcTemplate,
            BookingTodayRowMapper rowMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.rowMapper = rowMapper;
    }

    @Override
    public List<BookingTodayDto> getTodayBookings(
            String vendorId,
            LocalDate date) {

        return jdbcTemplate.query(
                getTodayBookingsByVendor,
                rowMapper,
                vendorId,
                date.toString()
        );
    }
}
