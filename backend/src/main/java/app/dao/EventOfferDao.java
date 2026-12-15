package app.dao;

import java.util.List;
import app.entity.*;
import app.dto.*;

public interface EventOfferDao {
    List<EventOffer> findAll(String vendorId, String eventId);

    EventOffer findById(String vendorId, String eventId, String offerId);

    String nextId();

    int add(String vendorId, EventOffer entity);

    int update(String vendorId, EventOffer entity);

    int delete(String vendorId, String eventId, String offerId);

}

