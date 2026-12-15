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
public class EventOverviewDaoImpl implements EventOverviewDao {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EventDashboardRowMapper eventDashboardRowMapper;

    @Value("${events.individual.event.overview.bookings}")
    private String eventOverviewBookingsQuery;

    @Value("${events.individual.event.overview.categories}")
    private String eventOverviewCategoriesQuery;

    @Value("${events.individual.event.overview.capacity}")
    private String eventOverviewCapacityQuery;

    @Value("${events.individual.event.overview.week}")
    private String eventOverviewWeekQuery;

    @Value("${events.individual.event.overview.hours}")
    private String eventOverviewHoursQuery;

    @Override
    public Long countBookings(String vendorId) {
        return jdbcTemplate.queryForObject(
                eventOverviewBookingsQuery,
                Long.class,
                vendorId, vendorId, vendorId, vendorId
        );
    }

    @Override
    public Long countCategories(String vendorId) {
        return jdbcTemplate.queryForObject(eventOverviewCategoriesQuery, Long.class, vendorId);
    }

    @Override
    public Long totalCapacity(String vendorId) {
        return jdbcTemplate.query(eventOverviewCapacityQuery, (rs, rowNum) -> rs.getLong("total_capacity"), vendorId)
                .stream()
                .findFirst()
                .orElse(0L);
    }

    @Override
    public List<WeeklyTicketSalesDto> weeklySales(String vendorId) {
        return jdbcTemplate.query(
                eventOverviewWeekQuery,
                eventDashboardRowMapper.weeklyTicketSalesDtoMapper(),
                vendorId, vendorId, vendorId, vendorId
        );
    }

    @Override
    public String operatingHours(String vendorId) {
        return jdbcTemplate.query(
                eventOverviewHoursQuery,
                (rs, rowNum) -> rs.getString(1),
                vendorId)
                .stream()
                .filter(java.util.Objects::nonNull)
                .findFirst()
                .orElse(null);
    }

}

