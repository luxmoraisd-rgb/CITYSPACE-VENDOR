package app.service;

import java.util.List;
import app.dto.*;

public interface EventTicketCategoryService {
    List<EventTicketCategoryDto> list(String vendorId, String eventId);

    String add(String vendorId, String eventId, EventTicketCategoryDto dto);

    void update(String vendorId, String eventId, String recordId, EventTicketCategoryDto dto);

    void delete(String vendorId, String eventId, String recordId);
    String save(String vendorId, String eventId, String recordId, EventTicketCategoryDto dto);
}

