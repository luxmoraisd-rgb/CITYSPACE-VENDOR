package app.dao;

import app.dto.PlayProfileSettingsResponse;

public interface PlayProfileSettingsDao {

    PlayProfileSettingsResponse getProfileSettings(String vendorId);
}