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
import org.springframework.transaction.annotation.Propagation;
import app.util.SequentialIdGenerator;

@Repository
@Transactional(readOnly = true)
@PropertySource("classpath:sql.properties")
public class EventSlotDaoImpl implements EventSlotDao {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EventDashboardRowMapper eventDashboardRowMapper;

    @Autowired
    private SequentialIdGenerator sequentialIdGenerator;

    @Value("${events.individual.event.slot.id.max}")
    private String eventSlotIdMaxQuery;

    @Value("${events.individual.event.slot.list}")
    private String eventSlotListQuery;

    @Value("${events.individual.event.slot.find}")
    private String eventSlotFindQuery;

    @Value("${events.individual.event.slot.add}")
    private String eventSlotAddQuery;

    @Value("${events.individual.event.slot.update}")
    private String eventSlotUpdateQuery;

    @Value("${events.individual.event.slot.delete}")
    private String eventSlotDeleteQuery;

    @Override
    public List<EventSlot> findAll(String vendorId, String eventId) {
        return jdbcTemplate.query(eventSlotListQuery, eventDashboardRowMapper.eventSlotMapper(), vendorId, eventId, eventId);
    }

    @Override
    public EventSlot findById(String vendorId, String eventId, String slotId) {
        return jdbcTemplate.query(
                eventSlotFindQuery,
                eventDashboardRowMapper.eventSlotMapper(),
                vendorId,
                eventId,
                slotId)
                .stream()
                .findFirst()
                .orElse(null);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public String nextId() {
        return sequentialIdGenerator.nextId("SLT", eventSlotIdMaxQuery);
    }

    @Override
    @Transactional
    public int add(String vendorId, EventSlot entity) {
        return jdbcTemplate.update(
                eventSlotAddQuery,
                entity.getSlotId(),
                entity.getSlotDate(),
                entity.getSlotTime(),
                entity.getTotalCapacity(),
                entity.getTotalCapacity(),
                entity.getStatus(),
                entity.getEndTime(),
                entity.getEventId(),
                vendorId
        );
    }

    @Override
    @Transactional
    public int update(String vendorId, EventSlot entity) {
        return jdbcTemplate.update(
                eventSlotUpdateQuery,
                entity.getSlotDate(),
                entity.getSlotTime(),
                entity.getTotalCapacity(),
                entity.getTotalCapacity(),
                entity.getStatus(),
                entity.getEndTime(),
                vendorId,
                entity.getEventId(),
                entity.getSlotId()
        );
    }

    @Override
    @Transactional
    public int delete(String vendorId, String eventId, String slotId) {
        return jdbcTemplate.update(eventSlotDeleteQuery, vendorId, eventId, slotId);
    }

}

