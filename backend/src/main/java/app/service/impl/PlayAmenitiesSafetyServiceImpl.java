package app.service.impl;

import org.springframework.stereotype.Service;

import app.dao.PlayAmenitiesSafetyDao;
import app.dto.PlayAmenitiesSafetyRequest;
import app.dto.PlayAmenitiesSafetyResponse;
import app.service.PlayAmenitiesSafetyService;

@Service
public class PlayAmenitiesSafetyServiceImpl
        implements PlayAmenitiesSafetyService {

    private final PlayAmenitiesSafetyDao playAmenitiesSafetyDao;

    public PlayAmenitiesSafetyServiceImpl(
            PlayAmenitiesSafetyDao playAmenitiesSafetyDao) {
        this.playAmenitiesSafetyDao = playAmenitiesSafetyDao;
    }

    @Override
    public PlayAmenitiesSafetyResponse getAmenitiesSafety(String vendorId) {
        return playAmenitiesSafetyDao.getAmenitiesSafety(vendorId);
    }

    @Override
    public int updateAmenitiesSafety(PlayAmenitiesSafetyRequest request) {
        return playAmenitiesSafetyDao.updateAmenitiesSafety(request);
    }
}