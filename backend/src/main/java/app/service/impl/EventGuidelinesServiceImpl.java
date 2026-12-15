package app.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.EventGuidelinesDao;
import app.dao.EventDao;
import app.dao.EventSettingsDao;
import app.dto.EventGuidelinesDto;
import app.entity.EventGuidelines;
import app.service.EventGuidelinesService;

import lombok.RequiredArgsConstructor;

import static app.util.EventServiceSupport.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventGuidelinesServiceImpl 
        implements EventGuidelinesService {

    private final EventGuidelinesDao dao;
    private final EventDao events;
    private final EventSettingsDao settings;

    // GET EVENT GUIDELINES

    @Override
    public EventGuidelinesDto list(
            String vendorId,
            String eventId) {

        // Validate vendor
        vendor(settings, vendorId, false);

        // Validate event
        found(events.findById(vendorId, eventId));

        // Retrieve guidelines from database
        EventGuidelines guidelines = dao.find(
                vendorId,
                eventId);

        // Return empty DTO if guidelines do not exist
        if (guidelines == null) {

            EventGuidelinesDto dto =
                    new EventGuidelinesDto();

            dto.setEventId(eventId);

            return dto;
        }

        // Convert Entity to DTO
        return copy(
                guidelines,
                new EventGuidelinesDto());
    }

    // SAVE OR UPDATE EVENT GUIDELINES

    @Override
    @Transactional
    public void save(
            String vendorId,
            String eventId,
            EventGuidelinesDto dto) {

        // Validate request
        require(dto != null, "Request is required");

        // Validate vendor
        vendor(settings, vendorId, true);

        // Validate and lock event
        lock(events, vendorId, eventId);

        // Convert DTO to Entity
        EventGuidelines guidelines = copy(
                dto,
                new EventGuidelines());

        guidelines.setEventId(eventId);

        // Save guidelines in MySQL
        dao.save(vendorId, guidelines);
    }
}