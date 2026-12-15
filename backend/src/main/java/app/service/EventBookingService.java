package app.service;

import java.util.List;
import app.dto.*;

public interface EventBookingService {
    List<EventBookingDto> list(String vendorId, String eventId);
}

