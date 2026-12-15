package app.dao;

import java.util.List;
import app.entity.*;
import app.dto.*;

public interface EventSlotDao {
    List<EventSlot> findAll(String vendorId, String eventId);

    EventSlot findById(String vendorId, String eventId, String slotId);

    String nextId();

    int add(String vendorId, EventSlot entity);

    int update(String vendorId, EventSlot entity);

    int delete(String vendorId, String eventId, String slotId);

}

