package app.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import app.dao.PlayCourtDao;
import app.dto.PlayCourtRequest;
import app.dto.PlayCourtResponse;
import app.service.PlayCourtService;

@Service
public class PlayCourtServiceImpl implements PlayCourtService {

    private final PlayCourtDao playCourtDao;

    public PlayCourtServiceImpl(PlayCourtDao playCourtDao) {
        this.playCourtDao = playCourtDao;
    }

    @Override
    public int addCourt(PlayCourtRequest request) {
        return playCourtDao.addCourt(request);
    }

    @Override
    public List<PlayCourtResponse> getCourts(String vendorId) {
        return playCourtDao.getCourts(vendorId);
    }

    @Override
    public int updateCourt(PlayCourtRequest request) {
        return playCourtDao.updateCourt(request);
    }

    @Override
    public int deleteCourt(Long courtId, String vendorId) {
        return playCourtDao.deleteCourt(courtId, vendorId);
    }
}