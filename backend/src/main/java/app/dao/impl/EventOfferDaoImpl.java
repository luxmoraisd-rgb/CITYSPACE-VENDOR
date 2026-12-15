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
public class EventOfferDaoImpl implements EventOfferDao {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EventDashboardRowMapper eventDashboardRowMapper;

    @Autowired
    private SequentialIdGenerator sequentialIdGenerator;

    @Value("${events.individual.event.offer.id.max}")
    private String eventOfferIdMaxQuery;

    @Value("${events.individual.event.offer.list}")
    private String eventOfferListQuery;

    @Value("${events.individual.event.offer.find}")
    private String eventOfferFindQuery;

    @Value("${events.individual.event.offer.add}")
    private String eventOfferAddQuery;

    @Value("${events.individual.event.offer.update}")
    private String eventOfferUpdateQuery;

    @Value("${events.individual.event.offer.delete}")
    private String eventOfferDeleteQuery;

    @Override
    public List<EventOffer> findAll(String vendorId, String eventId) {
        return jdbcTemplate.query(eventOfferListQuery, eventDashboardRowMapper.eventOfferMapper(), vendorId, eventId, eventId);
    }

    @Override
    public EventOffer findById(String vendorId, String eventId, String offerId) {
        return jdbcTemplate.query(
                eventOfferFindQuery,
                eventDashboardRowMapper.eventOfferMapper(),
                vendorId,
                eventId,
                offerId)
                .stream()
                .findFirst()
                .orElse(null);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public String nextId() {
        return sequentialIdGenerator.nextId("OFR", eventOfferIdMaxQuery);
    }

    @Override
    @Transactional
    public int add(String vendorId, EventOffer entity) {
        return jdbcTemplate.update(
                eventOfferAddQuery,
                entity.getOfferId(),
                entity.getOfferTitle(),
                entity.getDescription(),
                entity.getStartDate(),
                entity.getEndDate(),
                entity.getSlotsLeft(),
                entity.getBookingRequired(),
                entity.getStatus(),
                entity.getEventId(),
                vendorId
        );
    }

    @Override
    @Transactional
    public int update(String vendorId, EventOffer entity) {
        return jdbcTemplate.update(
                eventOfferUpdateQuery,
                entity.getOfferTitle(),
                entity.getDescription(),
                entity.getStartDate(),
                entity.getEndDate(),
                entity.getSlotsLeft(),
                entity.getBookingRequired(),
                entity.getStatus(),
                vendorId,
                entity.getEventId(),
                entity.getOfferId()
        );
    }

    @Override
    @Transactional
    public int delete(String vendorId, String eventId, String offerId) {
        return jdbcTemplate.update(eventOfferDeleteQuery, vendorId, eventId, offerId);
    }

}

