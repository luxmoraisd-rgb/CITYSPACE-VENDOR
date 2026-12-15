package app.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.EventOverviewDao;
import app.dao.EventSettingsDao;
import app.dto.EventOverviewDto;
import app.service.EventOverviewService;

import lombok.RequiredArgsConstructor;

import static app.util.EventServiceSupport.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventOverviewServiceImpl implements EventOverviewService {

    private final EventOverviewDao dao;
    private final EventSettingsDao settings;

    // GET EVENT OVERVIEW DASHBOARD

    @Override
    public EventOverviewDto list(String vendorId) {

        // Validate vendor
        vendor(settings, vendorId, false);

        // Retrieve dashboard statistics
        return new EventOverviewDto(
                dao.countBookings(vendorId),
                dao.countCategories(vendorId),
                dao.totalCapacity(vendorId),
                dao.operatingHours(vendorId),
                dao.weeklySales(vendorId)
        );
    }
}