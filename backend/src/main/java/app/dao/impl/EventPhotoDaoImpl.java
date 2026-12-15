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
public class EventPhotoDaoImpl implements EventPhotoDao {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EventDashboardRowMapper eventDashboardRowMapper;

    @Value("${events.individual.event.photo.list}")
    private String eventPhotoListQuery;

    @Value("${events.individual.event.photo.find}")
    private String eventPhotoFindQuery;

    @Value("${events.individual.event.photo.add}")
    private String eventPhotoAddQuery;

    @Value("${events.individual.event.photo.delete}")
    private String eventPhotoDeleteQuery;

    @Value("${events.individual.event.photo.update}")
    private String eventPhotoUpdateQuery;

    @Override
    public List<EventPhoto> findAll(String vendorId, String eventId) {
        return jdbcTemplate.query(eventPhotoListQuery, eventDashboardRowMapper.eventPhotoMapper(), vendorId, eventId, eventId);
    }

    @Override
    public EventPhoto findById(String vendorId, String eventId, Long photoId) {
        return jdbcTemplate.query(
                eventPhotoFindQuery,
                eventDashboardRowMapper.eventPhotoMapper(),
                vendorId,
                eventId,
                photoId)
                .stream()
                .findFirst()
                .orElse(null);
    }

    @Override
    @Transactional
    public int add(String vendorId, EventPhoto entity) {
        return jdbcTemplate.update(
                eventPhotoAddQuery,
                entity.getEventId(),
                entity.getPhotoName(),
                entity.getPhotoPath(),
                entity.getFileType(),
                entity.getFileSize()
        );
    }

    @Override
    @Transactional
    public int update(String vendorId, EventPhoto entity) {
        return jdbcTemplate.update(
                eventPhotoUpdateQuery,
                entity.getPhotoName(),
                entity.getPhotoPath(),
                entity.getFileType(),
                entity.getFileSize(),
                vendorId,
                entity.getEventId(),
                entity.getPhotoId()
        );
    }

    @Override
    @Transactional
    public int delete(String vendorId, String eventId, Long photoId) {
        return jdbcTemplate.update(eventPhotoDeleteQuery, vendorId, eventId, photoId);
    }

}

