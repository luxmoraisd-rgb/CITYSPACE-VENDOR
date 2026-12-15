package app.service;

import java.util.List;

import app.dto.PlayTimeSlotRequest;
import app.dto.PlayTimeSlotResponse;

public interface PlayTimeSlotService {

    int addTimeSlot(PlayTimeSlotRequest request);

    List<PlayTimeSlotResponse> getTimeSlots(String vendorId, Long courtId);

    int updateTimeSlot(PlayTimeSlotRequest request);

    int deleteTimeSlot(Long slotId, String vendorId);
}