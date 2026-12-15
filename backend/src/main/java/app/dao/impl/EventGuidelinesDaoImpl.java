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
public class EventGuidelinesDaoImpl implements EventGuidelinesDao {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EventDashboardRowMapper eventDashboardRowMapper;

    @Value("${events.individual.event.guidelines.find}")
    private String eventGuidelinesFindQuery;

    @Value("${events.individual.event.guidelines.save}")
    private String eventGuidelinesSaveQuery;

    @Override
    public EventGuidelines find(String vendorId, String eventId) {
        return jdbcTemplate.query(
                eventGuidelinesFindQuery,
                eventDashboardRowMapper.eventGuidelinesMapper(),
                vendorId,
                eventId)
                .stream()
                .findFirst()
                .orElse(null);
    }

    @Override
    @Transactional
    public int save(String vendorId, EventGuidelines entity) {
        return jdbcTemplate.update(
                eventGuidelinesSaveQuery,
                entity.getInclusions(),
                entity.getGuidelines(),
                entity.getCancellationPolicy(),
                entity.getFaqs(),
                entity.getEventId(),
                vendorId,
                entity.getInclusions(),
                entity.getGuidelines(),
                entity.getCancellationPolicy(),
                entity.getFaqs()
        );
    }

}

