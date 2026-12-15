package app.service;

import app.dto.PlayOperatingHoursRequest;
import app.dto.PlayOperatingHoursResponse;

public interface PlayOperatingHoursService {

    PlayOperatingHoursResponse getOperatingHours(String vendorId);

    int updateOperatingHours(PlayOperatingHoursRequest request);
}