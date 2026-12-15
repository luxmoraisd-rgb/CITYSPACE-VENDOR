package app.dao;

import java.util.List;
import app.entity.*;
import app.dto.*;

public interface EventTicketCategoryDao {
    List<EventTicketCategory> findAll(String vendorId, String eventId);

    EventTicketCategory findById(String vendorId, String eventId, String ticketCategoryId);

    String nextId();

    int add(String vendorId, EventTicketCategory entity);

    int update(String vendorId, EventTicketCategory entity);

    int delete(String vendorId, String eventId, String ticketCategoryId);

}

