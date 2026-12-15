package app.service.impl;

import java.util.List;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import app.dao.EventTicketCategoryDao;
import app.dao.EventDao;
import app.dao.EventSettingsDao;
import app.dto.EventTicketCategoryDto;
import app.entity.EventTicketCategory;
import app.service.EventTicketCategoryService;

import lombok.RequiredArgsConstructor;

import static app.util.EventServiceSupport.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventTicketCategoryServiceImpl 
        implements EventTicketCategoryService {

    private final EventTicketCategoryDao dao;
    private final EventDao events;
    private final EventSettingsDao settings;

    // GET ALL TICKET CATEGORIES

    @Override
    public List<EventTicketCategoryDto> list(
            String vendorId,
            String eventId) {

        vendor(settings, vendorId, false);

        return dao.findAll(vendorId, eventId)
                .stream()
                .map(category -> copy(
                        category,
                        new EventTicketCategoryDto()))
                .toList();
    }

    // CREATE TICKET CATEGORY

    @Override
    @Transactional
    public String add(
            String vendorId,
            String eventId,
            EventTicketCategoryDto dto) {

        require(dto != null, "Request is required");

        vendor(settings, vendorId, true);

        lock(events, vendorId, eventId);

        EventTicketCategory category = copy(
                dto,
                new EventTicketCategory());

        category.setEventId(eventId);

        category.setTicketCategoryId(dao.nextId());

        // Validate ticket category
        validateCategory(category);

        // Initialize available capacity
        category.setAvailableCapacity(
                category.getCapacity());

        // Save ticket category in MySQL
        changed(dao.add(vendorId, category));

        return category.getTicketCategoryId();
    }

    // UPDATE TICKET CATEGORY

    @Override
    @Transactional
    public void update(
            String vendorId,
            String eventId,
            String recordId,
            EventTicketCategoryDto dto) {

        require(dto != null, "Request is required");

        text(recordId, "recordId");

        vendor(settings, vendorId, true);

        lock(events, vendorId, eventId);

        // Retrieve existing ticket category
        EventTicketCategory existingCategory = found(
                dao.findById(
                        vendorId,
                        eventId,
                        recordId));

        EventTicketCategory category = copy(
                dto,
                new EventTicketCategory());

        category.setEventId(eventId);

        category.setTicketCategoryId(recordId);

        // Validate ticket category
        validateCategory(category);

        // Calculate existing booked capacity
        int bookedCapacity =
                calculateBookedCapacity(existingCategory);

        // Prevent invalid capacity reduction
        if (category.getCapacity() < bookedCapacity) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Total capacity cannot be less than "
                            + "existing booked capacity");
        }

        // Preserve existing bookings
        category.setAvailableCapacity(
                category.getCapacity() - bookedCapacity);

        // Update ticket category in MySQL
        changed(dao.update(vendorId, category));
    }

    // DELETE TICKET CATEGORY

    @Override
    @Transactional
    public void delete(
            String vendorId,
            String eventId,
            String recordId) {

        text(recordId, "recordId");

        vendor(settings, vendorId, true);

        lock(events, vendorId, eventId);

        // Validate existing ticket category
        found(dao.findById(
                vendorId,
                eventId,
                recordId));

        // Prevent deletion if bookings exist
        if (dao.delete(
                vendorId,
                eventId,
                recordId) != 1) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot delete: booking history "
                            + "or reserved capacity exists");
        }
    }

    // CREATE OR UPDATE TICKET CATEGORY

    @Override
    @Transactional
    public String save(
            String vendorId,
            String eventId,
            String recordId,
            EventTicketCategoryDto dto) {

        require(dto != null, "Request is required");

        require(
                dto.getTicketCategoryId() == null
                        || Objects.equals(
                                dto.getTicketCategoryId(),
                                recordId),

                "Body ID must match the query parameter; "
                        + "omit both IDs for create");

        // Create ticket category
        if (recordId == null) {

            return add(vendorId, eventId, dto);
        }

        // Update ticket category
        require(!recordId.isBlank(), "Invalid recordId");

        update(
                vendorId,
                eventId,
                recordId,
                dto);

        return recordId;
    }

    // VALIDATE TICKET CATEGORY

    private void validateCategory(
            EventTicketCategory category) {

        text(category.getTier(), "tier");

        price(category.getPrice());

        capacity(category.getCapacity());

        // Default persons per ticket
        if (category.getPersonsPerTicket() == null) {

            category.setPersonsPerTicket(1);
        }

        capacity(category.getPersonsPerTicket());

        category.setStatus(
                status(category.getStatus()));
    }

    // CALCULATE EXISTING BOOKED CAPACITY

    private int calculateBookedCapacity(
            EventTicketCategory category) {

        if (category.getCapacity() == null
                || category.getAvailableCapacity() == null
                || category.getAvailableCapacity() < 0
                || category.getAvailableCapacity()
                        > category.getCapacity()) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Invalid existing ticket capacity");
        }

        return category.getCapacity()
                - category.getAvailableCapacity();
    }
}