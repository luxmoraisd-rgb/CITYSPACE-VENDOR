package app.service;

import java.util.List;
import app.dto.*;

public interface EventOfferService {
    List<EventOfferDto> list(String vendorId, String eventId);

    String add(String vendorId, String eventId, EventOfferDto dto);

    void update(String vendorId, String eventId, String recordId, EventOfferDto dto);

    void delete(String vendorId, String eventId, String recordId);
    String save(String vendorId, String eventId, String recordId, EventOfferDto dto);
}

