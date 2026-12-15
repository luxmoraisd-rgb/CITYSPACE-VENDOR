package app.dao;

import java.util.List;
import app.entity.*;
import app.dto.*;

public interface EventBookingDao {
    List<EventBooking> findAll(String vendorId, String eventId);

}

