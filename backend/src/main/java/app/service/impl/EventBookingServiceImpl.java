package app.service.impl;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.EventBookingDao;
import app.dao.EventSettingsDao;
import app.dto.EventBookingDto;
import app.service.EventBookingService;

import lombok.RequiredArgsConstructor;

import static app.util.EventServiceSupport.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventBookingServiceImpl implements EventBookingService {

    private final EventBookingDao dao;
    private final EventSettingsDao settings;

    // GET ALL EVENT BOOKINGS

    @Override
    public List<EventBookingDto> list(
            String vendorId,
            String eventId) {

        // Validate vendor
        vendor(settings, vendorId, false);

        // Retrieve booking details
        return dao.findAll(vendorId, eventId)
                .stream()
                .map(booking -> {

                    EventBookingDto dto = copy(
                            booking,
                            new EventBookingDto());

                    dto.setDetails(buildBookingDetails(dto));

                    return dto;
                })
                .toList();
    }

    // BUILD BOOKING DETAILS

    private String buildBookingDetails(EventBookingDto dto) {

        String tierLabel = dto.getTicketTier() != null && !dto.getTicketTier().isBlank()
                ? dto.getTicketTier().trim()
                : null;
        String ticketLabel = dto.getNumberOfTickets() != null && dto.getNumberOfTickets() > 0
                ? dto.getNumberOfTickets() + (dto.getNumberOfTickets() == 1 ? " ticket" : " tickets")
                : null;
        String promoLabel = dto.getPromoCode() != null && !dto.getPromoCode().isBlank()
                ? "Promo " + dto.getPromoCode().trim()
                : null;

        return String.join(
                " · ",
                Stream.of(
                        dto.getEventName(),
                        tierLabel,
                        ticketLabel,
                        dto.getSlotTiming(),
                        dto.getPaymentMethod(),
                        promoLabel)
                        .filter(value -> value != null && !value.isBlank())
                        .toList());
    }
}