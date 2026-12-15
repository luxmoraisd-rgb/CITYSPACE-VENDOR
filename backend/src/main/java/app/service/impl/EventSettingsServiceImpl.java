package app.service.impl;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.EventSettingsDao;
import app.dto.EventSettingsDto;
import app.service.EventSettingsService;

import lombok.RequiredArgsConstructor;

import static app.util.EventServiceSupport.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventSettingsServiceImpl implements EventSettingsService {

    private final EventSettingsDao dao;

    // GET EVENT SETTINGS

    @Override
    public EventSettingsDto list(String vendorId) {

        // Validate vendor ID
        text(vendorId, "vendorId");

        // Retrieve vendor settings from MySQL
        return found(dao.find(vendorId));
    }
}