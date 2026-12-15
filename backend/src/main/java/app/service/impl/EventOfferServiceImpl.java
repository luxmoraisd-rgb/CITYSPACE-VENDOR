package app.service.impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.EventOfferDao;
import app.dao.EventDao;
import app.dao.EventSettingsDao;
import app.dto.EventOfferDto;
import app.entity.EventOffer;
import app.service.EventOfferService;

import lombok.RequiredArgsConstructor;

import static app.util.EventServiceSupport.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventOfferServiceImpl implements EventOfferService {

    private final EventOfferDao dao;
    private final EventDao events;
    private final EventSettingsDao settings;

    // GET ALL EVENT OFFERS

    @Override
    public List<EventOfferDto> list(
            String vendorId,
            String eventId) {

        vendor(settings, vendorId, false);

        return dao.findAll(vendorId, eventId)
                .stream()
                .map(offer -> copy(offer, new EventOfferDto()))
                .toList();
    }

    // CREATE EVENT OFFER

    @Override
    @Transactional
    public String add(
            String vendorId,
            String eventId,
            EventOfferDto dto) {

        require(dto != null, "Request is required");

        vendor(settings, vendorId, true);

        lock(events, vendorId, eventId);

        EventOffer offer = copy(dto, new EventOffer());

        offer.setEventId(eventId);

        offer.setOfferId(dao.nextId());

        // Validate and prepare offer
        validateOffer(offer);

        // Save offer in MySQL
        changed(dao.add(vendorId, offer));

        return offer.getOfferId();
    }

    // UPDATE EVENT OFFER

    @Override
    @Transactional
    public void update(
            String vendorId,
            String eventId,
            String recordId,
            EventOfferDto dto) {

        require(dto != null, "Request is required");

        text(recordId, "recordId");

        vendor(settings, vendorId, true);

        lock(events, vendorId, eventId);

        // Validate existing offer
        found(dao.findById(
                vendorId,
                eventId,
                recordId));

        EventOffer offer = copy(dto, new EventOffer());

        offer.setEventId(eventId);

        offer.setOfferId(recordId);

        // Validate and prepare offer
        validateOffer(offer);

        // Update offer in MySQL
        changed(dao.update(vendorId, offer));
    }

    // DELETE EVENT OFFER

    @Override
    @Transactional
    public void delete(
            String vendorId,
            String eventId,
            String recordId) {

        text(recordId, "recordId");

        vendor(settings, vendorId, true);

        lock(events, vendorId, eventId);

        // Validate existing offer
        found(dao.findById(
                vendorId,
                eventId,
                recordId));

        // Delete offer from MySQL
        changed(dao.delete(
                vendorId,
                eventId,
                recordId));
    }

    // CREATE OR UPDATE EVENT OFFER

    @Override
    @Transactional
    public String save(
            String vendorId,
            String eventId,
            String recordId,
            EventOfferDto dto) {

        require(dto != null, "Request is required");

        require(
                dto.getOfferId() == null
                        || Objects.equals(
                                dto.getOfferId(),
                                recordId),

                "Body ID must match the query parameter; "
                        + "omit both IDs for create");

        // Create new offer
        if (recordId == null) {

            return add(vendorId, eventId, dto);
        }

        // Update existing offer
        require(!recordId.isBlank(), "Invalid recordId");

        update(
                vendorId,
                eventId,
                recordId,
                dto);

        return recordId;
    }

    // VALIDATE OFFER DETAILS

    private void validateOffer(EventOffer offer) {

        text(offer.getOfferTitle(), "offerTitle");

        require(
                offer.getStartDate() != null
                        && offer.getEndDate() != null
                        && !offer.getEndDate()
                                .isBefore(offer.getStartDate()),

                "Invalid offer dates");

        require(
                offer.getSlotsLeft() != null
                        && offer.getSlotsLeft() >= 0,

                "Invalid slotsLeft");

        offer.setBookingRequired(
                Boolean.TRUE.equals(
                        offer.getBookingRequired()));

        offer.setStatus(
                calculateOfferStatus(
                        offer.getStartDate(),
                        offer.getEndDate()));
    }

    // CALCULATE OFFER STATUS

    private String calculateOfferStatus(
            LocalDate startDate,
            LocalDate endDate) {

        LocalDate today = LocalDate.now();

        if (endDate.isBefore(today)) {

            return "EXPIRED";
        }

        if (startDate.isAfter(today)) {

            return "UPCOMING";
        }

        return "ACTIVE";
    }
}