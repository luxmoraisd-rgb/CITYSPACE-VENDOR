package app.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import app.dao.PlayTimeSlotDao;
import app.dto.PlayTimeSlotRequest;
import app.dto.PlayTimeSlotResponse;
import app.service.PlayTimeSlotService;

@Service
public class PlayTimeSlotServiceImpl implements PlayTimeSlotService {

    private final PlayTimeSlotDao playTimeSlotDao;

    public PlayTimeSlotServiceImpl(PlayTimeSlotDao playTimeSlotDao) {
        this.playTimeSlotDao = playTimeSlotDao;
    }

    @Override
    public int addTimeSlot(PlayTimeSlotRequest request) {
        return playTimeSlotDao.addTimeSlot(request);
    }

    @Override
    public List<PlayTimeSlotResponse> getTimeSlots(
            String vendorId, Long courtId) {
        return playTimeSlotDao.getTimeSlots(vendorId, courtId);
    }

    @Override
    public int updateTimeSlot(PlayTimeSlotRequest request) {
        return playTimeSlotDao.updateTimeSlot(request);
    }

    @Override
    public int deleteTimeSlot(Long slotId, String vendorId) {
        return playTimeSlotDao.deleteTimeSlot(slotId, vendorId);
    }
}