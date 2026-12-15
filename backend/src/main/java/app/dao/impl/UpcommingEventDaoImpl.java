
package app.dao.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.UpcommingEventDao;
import app.entity.UpcommingEvent;
import app.mapper.UpcommingEventRowMapper;

@Repository
public class UpcommingEventDaoImpl
        implements UpcommingEventDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private UpcommingEventRowMapper upcommingEventRowMapper;

    @Value("${upcommingevent.getByVendorId}")
    private String getUpcomingEventsQuery;

    @Override
    public List<UpcommingEvent> getUpcomingEvents(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate) {

        return jdbcTemplate.query(
                getUpcomingEventsQuery,
                upcommingEventRowMapper,
                vendorId,
                startDate,
                endDate
        );
    }
}
