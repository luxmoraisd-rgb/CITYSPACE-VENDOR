package app.dao.impl;

import java.util.List;
import app.entity.*;
import app.dto.*;
import app.dao.*;
import app.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
@PropertySource("classpath:sql.properties")
public class EventBookingDaoImpl implements EventBookingDao {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EventDashboardRowMapper eventDashboardRowMapper;

    @Value("${events.individual.event.booking.list}")
    private String eventBookingListQuery;

    @Override
    public List<EventBooking> findAll(String vendorId, String eventId) {
        return jdbcTemplate.query(
                eventBookingListQuery,
                eventDashboardRowMapper.eventBookingMapper(),
                vendorId, vendorId, eventId, eventId,
                vendorId, vendorId, eventId, eventId
        );
    }

}

