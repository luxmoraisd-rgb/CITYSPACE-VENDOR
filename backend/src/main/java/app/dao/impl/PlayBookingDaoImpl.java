
package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.PlayBookingDao;
import app.dto.PlayBookingListRequest;
import app.dto.PlayBookingListResponse;
import app.mapper.PlayBookingMapper;

@Repository
public class PlayBookingDaoImpl implements PlayBookingDao {

    private final JdbcTemplate jdbcTemplate;
    private final PlayBookingMapper mapper;

    @Value("${play.booking.getAll}")
    private String getAllBookings;

    public PlayBookingDaoImpl(
            JdbcTemplate jdbcTemplate,
            PlayBookingMapper mapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.mapper = mapper;
    }

    @Override
    public List<PlayBookingListResponse> getBookings(
            PlayBookingListRequest request) {

        String vendorId = request.getVendorId();
        String date = request.getDate() != null ? request.getDate().toString() : null;

        return jdbcTemplate.query(
                getAllBookings,
                mapper,
                vendorId,
                vendorId,
                vendorId,
                date,
                date,
                vendorId,
                date,
                date
        );
    }
}
