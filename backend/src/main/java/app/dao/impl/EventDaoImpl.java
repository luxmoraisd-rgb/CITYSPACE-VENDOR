package app.dao.impl;

import java.util.List;
import com.fasterxml.jackson.core.JsonProcessingException;
import app.entity.*;
import app.dao.*;
import app.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Propagation;
import com.fasterxml.jackson.databind.ObjectMapper;
import app.util.SequentialIdGenerator;

@Repository
@Transactional(readOnly = true)
@PropertySource("classpath:sql.properties")
public class EventDaoImpl implements EventDao {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EventDashboardRowMapper eventDashboardRowMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SequentialIdGenerator sequentialIdGenerator;

    @Value("${events.individual.event.list}")
    private String eventListQuery;

    @Value("${events.individual.event.find}")
    private String eventFindQuery;

    @Value("${events.individual.event.lock}")
    private String eventLockQuery;

    @Value("${events.individual.event.add}")
    private String eventAddQuery;

    @Value("${events.individual.event.id.max}")
    private String eventIdMaxQuery;

    @Value("${events.individual.event.update}")
    private String eventUpdateQuery;

    @Value("${events.individual.event.artist.primary.sync}")
    private String primaryArtistSyncQuery;

    @Value("${events.individual.event.delete}")
    private String eventDeleteQuery;

    @Value("${events.individual.event.delete.lock}")
    private String eventDeleteLockQuery;

    @Value("${events.individual.event.delete.booking.count}")
    private String bookingCountQuery;

    @Value("${events.individual.event.delete.artist.paths}")
    private String artistPathsQuery;

    @Value("${events.individual.event.delete.photo.paths}")
    private String photoPathsQuery;

    @Value("${events.individual.event.delete.artists}")
    private String deleteArtistsQuery;

    @Value("${events.individual.event.delete.photos}")
    private String deletePhotosQuery;

    @Value("${events.individual.event.delete.guidelines}")
    private String deleteGuidelinesQuery;

    @Value("${events.individual.event.delete.offers}")
    private String deleteOffersQuery;

    @Value("${events.individual.event.delete.slots}")
    private String deleteSlotsQuery;

    @Value("${events.individual.event.delete.tickets}")
    private String deleteTicketsQuery;

    @Override
    public List<Event> findAll(String vendorId, String eventId) {
        return jdbcTemplate.query(eventListQuery, eventDashboardRowMapper.eventMapper(), vendorId, eventId, eventId);
    }

    @Override
    public Event findById(String vendorId, String eventId) {
        return jdbcTemplate.query(eventFindQuery, eventDashboardRowMapper.eventMapper(), vendorId, eventId).stream().findFirst().orElse(null);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Event lockEvent(String vendorId, String eventId) {
        return jdbcTemplate.query(eventLockQuery, eventDashboardRowMapper.eventMapper(), vendorId, eventId).stream().findFirst().orElse(null);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public String nextEventId() {
        return sequentialIdGenerator.nextId("CSEVT", eventIdMaxQuery);
    }

    private String eventImagesJson(Event event) {
        try {
            return objectMapper.writeValueAsString(
                    event.getEventImages() == null ? List.of() : event.getEventImages());
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Unable to serialize event images", exception);
        }
    }

    @Override
    @Transactional
    public int add(String vendorId, Event event) {
        return jdbcTemplate.update(
                eventAddQuery,
                event.getId(),
                vendorId,
                event.getUserId(),
                event.getEventName(),
                event.getEventDate(),
                event.getEventLocation(),
                event.getEventDescription(),
                eventImagesJson(event),
                event.getEventTime(),
                event.getEventStatus(),
                event.getEventPrice(),
                event.getLatitude(),
                event.getPhoneNo(),
                event.getLongitude(),
                event.getCategoryId(),
                event.getCategoryName(),
                event.getSubcategoryId(),
                event.getSubcategoryName(),
                event.getArtistName(),
                event.getArtistBio(),
                event.getArtistImage(),
                event.getArtistHighlights(),
                event.getVipMultiplier(),
                event.getPremiumMultiplier(),
                event.getDurationMinutes(),
                event.getAgeLimit(),
                event.getOrganizer(),
                event.getVenueName(),
                event.getAddress(),
                vendorId,
                vendorId
        );
    }

    @Override
    @Transactional
    public int update(String vendorId, Event event) {
        return jdbcTemplate.update(
                eventUpdateQuery,
                event.getEventName(),
                event.getEventDate(),
                event.getEventLocation(),
                event.getEventDescription(),
                eventImagesJson(event),
                event.getEventTime(),
                event.getEventStatus(),
                event.getEventPrice(),
                event.getLatitude(),
                event.getPhoneNo(),
                event.getLongitude(),
                event.getCategoryId(),
                event.getCategoryName(),
                event.getSubcategoryId(),
                event.getSubcategoryName(),
                event.getDurationMinutes(),
                event.getAgeLimit(),
                event.getOrganizer(),
                event.getVenueName(),
                event.getAddress(),
                vendorId,
                event.getId(),
                vendorId,
                event.getId()
        );
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public int syncPrimaryArtist(String vendorId, String eventId) {
        return jdbcTemplate.update(primaryArtistSyncQuery, eventId, vendorId, eventId, vendorId);
    }


@Override
@Transactional
public int delete(String vendorId, String eventId) {

    return jdbcTemplate.update(
    		eventDeleteQuery,
            vendorId,
            eventId
    );
}

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Event lockEventForDelete(String vendorId, String eventId) {
        return jdbcTemplate.query(eventDeleteLockQuery, eventDashboardRowMapper.eventMapper(), vendorId, eventId)
                .stream().findFirst().orElse(null);
    }

    @Override
    public long countEventBookings(String vendorId, String eventId) {
        Long count = jdbcTemplate.queryForObject(bookingCountQuery, Long.class, vendorId, eventId);
        return count == null ? 0L : count;
    }

    @Override
    public List<String> findArtistImagePaths(String vendorId, String eventId) {
        return jdbcTemplate.queryForList(artistPathsQuery, String.class, vendorId, eventId);
    }

    @Override
    public List<String> findPhotoPaths(String vendorId, String eventId) {
        return jdbcTemplate.queryForList(photoPathsQuery, String.class, vendorId, eventId);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void deleteEventChildren(String vendorId, String eventId) {
        jdbcTemplate.update(deleteArtistsQuery, vendorId, eventId);
        jdbcTemplate.update(deletePhotosQuery, vendorId, eventId);
        jdbcTemplate.update(deleteGuidelinesQuery, vendorId, eventId);
        jdbcTemplate.update(deleteOffersQuery, vendorId, eventId);
        jdbcTemplate.update(deleteSlotsQuery, vendorId, eventId);
        jdbcTemplate.update(deleteTicketsQuery, vendorId, eventId);
    }
}