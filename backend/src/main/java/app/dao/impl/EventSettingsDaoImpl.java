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
public class EventSettingsDaoImpl implements EventSettingsDao {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EventDashboardRowMapper eventDashboardRowMapper;

    @Value("${events.individual.event.settings.find}")
    private String eventSettingsFindQuery;

    @Value("${events.individual.event.settings.status}")
    private String eventSettingsStatusQuery;

    @Override
    public EventSettingsDto find(String vendorId) {
        return jdbcTemplate.query(
                eventSettingsFindQuery,
                eventDashboardRowMapper.eventSettingsDtoMapper(),
                vendorId)
                .stream()
                .findFirst()
                .orElse(null);
    }

    @Override
    public String findVendorStatus(String vendorId) {
        return jdbcTemplate.query(
                eventSettingsStatusQuery,
                (rs, rowNum) -> rs.getString(1),
                vendorId)
                .stream()
                .filter(java.util.Objects::nonNull)
                .findFirst()
                .orElse(null);
    }

}

