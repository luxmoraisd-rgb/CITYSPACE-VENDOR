package app.dao;

import app.dto.PlayOperatingHoursRequest;
import app.dto.PlayOperatingHoursResponse;

public interface PlayOperatingHoursDao {

    PlayOperatingHoursResponse getOperatingHours(String vendorId);

    int updateOperatingHours(PlayOperatingHoursRequest request);
}