package app.dao;

import java.util.List;
import app.entity.*;
import app.dto.*;

public interface EventArtistDao {
    List<EventArtist> findAll(String vendorId, String eventId);

    EventArtist findById(String vendorId, String eventId, Long id);

    int add(String vendorId, EventArtist entity);

    int update(String vendorId, EventArtist entity);

    int delete(String vendorId, String eventId, Long id);

}

