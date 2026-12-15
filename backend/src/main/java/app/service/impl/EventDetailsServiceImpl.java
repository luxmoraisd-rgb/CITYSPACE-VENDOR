
package app.service.impl;

import app.dao.EventDetailsDao;
import app.dto.EventDetailsRequest;
import app.service.EventDetailsService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EventDetailsServiceImpl implements EventDetailsService {

    private final EventDetailsDao eventDetailsDao;

    public EventDetailsServiceImpl(EventDetailsDao eventDetailsDao) {
        this.eventDetailsDao = eventDetailsDao;
    }

    @Override
    @Transactional
    public boolean updateEventDetails(
            String vendorId,
            EventDetailsRequest request) {

        if (vendorId == null || vendorId.isBlank()) {
            throw new IllegalArgumentException("Vendor ID is required");
        }

        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        if (request.eventName() == null ||
                request.eventName().isBlank()) {
            throw new IllegalArgumentException("Event name is required");
        }

        if (request.totalEventCapacity() == null ||
                request.totalEventCapacity() <= 0) {
            throw new IllegalArgumentException(
                    "Total event capacity must be greater than zero"
            );
        }

        if (request.startDate() != null &&
                request.endDate() != null &&
                request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date"
            );
        }

        int result = eventDetailsDao.updateEventDetails(
                vendorId,
                request
        );

        if (result == 0) {
            throw new IllegalArgumentException(
                    "Event details not found for vendor ID: " + vendorId
            );
        }

        return true;
    }
}
