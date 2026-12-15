package app.service;

import java.util.List;
import app.dto.*;

public interface EventGuidelinesService {
    EventGuidelinesDto list(String vendorId, String eventId);

    void save(String vendorId, String eventId, EventGuidelinesDto dto);
}

