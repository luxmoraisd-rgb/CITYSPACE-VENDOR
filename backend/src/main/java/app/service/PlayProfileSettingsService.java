package app.service;

import app.dto.PlayProfileSettingsResponse;

public interface PlayProfileSettingsService {

    PlayProfileSettingsResponse getProfileSettings(String vendorId);

}