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
public class EventTicketCategoryDaoImpl implements EventTicketCategoryDao {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EventDashboardRowMapper eventDashboardRowMapper;

    @Autowired
    private SequentialIdGenerator sequentialIdGenerator;

    @Value("${events.individual.event.ticket.id.max}")
    private String eventTicketIdMaxQuery;

    @Value("${events.individual.event.ticket.list}")
    private String eventTicketListQuery;

    @Value("${events.individual.event.ticket.find}")
    private String eventTicketFindQuery;

    @Value("${events.individual.event.ticket.add}")
    private String eventTicketAddQuery;

    @Value("${events.individual.event.ticket.update}")
    private String eventTicketUpdateQuery;

    @Value("${events.individual.event.ticket.delete}")
    private String eventTicketDeleteQuery;

    @Override
    public List<EventTicketCategory> findAll(String vendorId, String eventId) {
        return jdbcTemplate.query(eventTicketListQuery, eventDashboardRowMapper.eventTicketCategoryMapper(), vendorId, eventId, eventId);
    }

    @Override
    public EventTicketCategory findById(String vendorId, String eventId, String ticketCategoryId) {
        return jdbcTemplate.query(
                eventTicketFindQuery,
                eventDashboardRowMapper.eventTicketCategoryMapper(),
                vendorId,
                eventId,
                ticketCategoryId)
                .stream()
                .findFirst()
                .orElse(null);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public String nextId() {
        return sequentialIdGenerator.nextId("TKT", eventTicketIdMaxQuery);
    }

    @Override
    @Transactional
    public int add(String vendorId, EventTicketCategory entity) {
        return jdbcTemplate.update(
                eventTicketAddQuery,
                entity.getTicketCategoryId(),
                entity.getTier(),
                entity.getPrice(),
                entity.getCapacity(),
                entity.getCapacity(),
                entity.getPersonsPerTicket(),
                entity.getPerks(),
                entity.getStatus(),
                entity.getEventId(),
                vendorId
        );
    }

    @Override
    @Transactional
    public int update(String vendorId, EventTicketCategory entity) {
        return jdbcTemplate.update(
                eventTicketUpdateQuery,
                entity.getTier(),
                entity.getPrice(),
                entity.getCapacity(),
                entity.getCapacity(),
                entity.getPersonsPerTicket(),
                entity.getPerks(),
                entity.getStatus(),
                vendorId,
                entity.getEventId(),
                entity.getTicketCategoryId()
        );
    }

    @Override
    @Transactional
    public int delete(String vendorId, String eventId, String ticketCategoryId) {
        return jdbcTemplate.update(eventTicketDeleteQuery, vendorId, eventId, ticketCategoryId);
    }

}

