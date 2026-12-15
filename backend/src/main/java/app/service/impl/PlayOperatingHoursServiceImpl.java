package app.service.impl;

import org.springframework.stereotype.Service;

import app.dao.PlayOperatingHoursDao;
import app.dto.PlayOperatingHoursRequest;
import app.dto.PlayOperatingHoursResponse;
import app.service.PlayOperatingHoursService;

@Service
public class PlayOperatingHoursServiceImpl
        implements PlayOperatingHoursService {

    private final PlayOperatingHoursDao playOperatingHoursDao;

    public PlayOperatingHoursServiceImpl(
            PlayOperatingHoursDao playOperatingHoursDao) {

        this.playOperatingHoursDao = playOperatingHoursDao;
    }

    @Override
    public PlayOperatingHoursResponse getOperatingHours(String vendorId) {

        return playOperatingHoursDao.getOperatingHours(vendorId);
    }

    @Override
    public int updateOperatingHours(
            PlayOperatingHoursRequest request) {

        return playOperatingHoursDao.updateOperatingHours(request);
    }
}