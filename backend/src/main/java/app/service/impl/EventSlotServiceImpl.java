package app.service.impl;

import java.util.List;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import app.dao.EventSlotDao;
import app.dao.EventDao;
import app.dao.EventSettingsDao;
import app.dto.EventSlotDto;
import app.entity.EventSlot;
import app.service.EventSlotService;

import lombok.RequiredArgsConstructor;

import static app.util.EventServiceSupport.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventSlotServiceImpl implements EventSlotService {

    private final EventSlotDao dao;
    private final EventDao events;
    private final EventSettingsDao settings;

    // GET ALL EVENT SLOTS

    @Override
    public List<EventSlotDto> list(
            String vendorId,
            String eventId) {

        vendor(settings, vendorId, false);

        return dao.findAll(vendorId, eventId)
                .stream()
                .map(this::slotDto)
                .toList();
    }

    // CREATE EVENT SLOT

    @Override
    @Transactional
    public String add(
            String vendorId,
            String eventId,
            EventSlotDto dto) {

        require(dto != null, "Request is required");

        vendor(settings, vendorId, true);

        lock(events, vendorId, eventId);

        EventSlot slot = copy(dto, new EventSlot());

        slot.setEventId(eventId);

        slot.setSlotId(dao.nextId());

        // Validate slot details
        validateSlot(slot);

        // New slot has no bookings
        slot.setAvailableCapacity(
                slot.getTotalCapacity());

        // Save slot in MySQL
        changed(dao.add(vendorId, slot));

        return slot.getSlotId();
    }

    // UPDATE EVENT SLOT

    @Override
    @Transactional
    public void update(
            String vendorId,
            String eventId,
            String recordId,
            EventSlotDto dto) {

        require(dto != null, "Request is required");

        text(recordId, "recordId");

        vendor(settings, vendorId, true);

        lock(events, vendorId, eventId);

        // Retrieve existing slot
        EventSlot existingSlot = found(
                dao.findById(
                        vendorId,
                        eventId,
                        recordId));

        EventSlot slot = copy(dto, new EventSlot());

        slot.setEventId(eventId);

        slot.setSlotId(recordId);

        validateSlot(slot);

        // Calculate existing booked capacity
        int bookedCapacity =
                calculateBookedCapacity(existingSlot);

        // Prevent reducing capacity below existing bookings
        if (slot.getTotalCapacity() < bookedCapacity) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Total capacity cannot be less than "
                            + "existing booked capacity");
        }

        // Preserve existing bookings
        slot.setAvailableCapacity(
                slot.getTotalCapacity() - bookedCapacity);

        // Update slot in MySQL
        changed(dao.update(vendorId, slot));
    }

    // DELETE EVENT SLOT

    @Override
    @Transactional
    public void delete(
            String vendorId,
            String eventId,
            String recordId) {

        text(recordId, "recordId");

        vendor(settings, vendorId, true);

        lock(events, vendorId, eventId);

        // Validate existing slot
        found(dao.findById(
                vendorId,
                eventId,
                recordId));

        // Prevent deletion when booking history exists
        if (dao.delete(vendorId, eventId, recordId) != 1) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete: booking history "
                            + "or reserved capacity exists");
        }
    }

    // CREATE OR UPDATE SLOT

    @Override
    @Transactional
    public String save(
            String vendorId,
            String eventId,
            String recordId,
            EventSlotDto dto) {

        require(dto != null, "Request is required");

        require(
                dto.getSlotId() == null
                        || Objects.equals(
                                dto.getSlotId(),
                                recordId),

                "Body ID must match the query parameter; "
                        + "omit both IDs for create");

        // Create new slot
        if (recordId == null) {

            return add(vendorId, eventId, dto);
        }

        // Update existing slot
        require(!recordId.isBlank(), "Invalid recordId");

        update(
                vendorId,
                eventId,
                recordId,
                dto);

        return recordId;
    }

    // VALIDATE SLOT DETAILS

    private void validateSlot(EventSlot slot) {

        date(slot.getSlotDate());

        require(
                time(slot.getEndTime())
                        .isAfter(time(slot.getSlotTime())),

                "End time must follow start time");

        capacity(slot.getTotalCapacity());

        slot.setStatus(status(slot.getStatus()));
    }

    // CALCULATE BOOKED CAPACITY

    private int calculateBookedCapacity(EventSlot slot) {

        if (slot.getTotalCapacity() == null
                || slot.getAvailableCapacity() == null
                || slot.getAvailableCapacity() < 0
                || slot.getAvailableCapacity()
                        > slot.getTotalCapacity()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invalid existing slot capacity");
        }

        return slot.getTotalCapacity()
                - slot.getAvailableCapacity();
    }

    // CONVERT ENTITY TO DTO

    private EventSlotDto slotDto(EventSlot slot) {

        EventSlotDto dto = copy(
                slot,
                new EventSlotDto());

        if (slot.getTotalCapacity() != null
                && slot.getAvailableCapacity() != null) {

            dto.setBookedCapacity(
                    slot.getTotalCapacity()
                            - slot.getAvailableCapacity());
        }

        return dto;
    }
}