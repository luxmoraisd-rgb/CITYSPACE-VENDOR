package app.service.impl;

import app.dao.PlayProfileSettingsDao;
import app.dto.PlayProfileSettingsResponse;
import app.service.PlayProfileSettingsService;

import org.springframework.stereotype.Service;

@Service
public class PlayProfileSettingsServiceImpl
        implements PlayProfileSettingsService {

    private final PlayProfileSettingsDao dao;

    public PlayProfileSettingsServiceImpl(PlayProfileSettingsDao dao) {
        this.dao = dao;
    }

    @Override
    public PlayProfileSettingsResponse getProfileSettings(String vendorId) {

        if (vendorId == null || vendorId.isBlank()) {
            throw new IllegalArgumentException("Vendor ID is required");
        }

        return dao.getProfileSettings(vendorId);
    }
}