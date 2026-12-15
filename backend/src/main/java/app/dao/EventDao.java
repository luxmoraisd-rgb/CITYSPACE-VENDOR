package app.dao;

import java.util.List;
import app.entity.*;
import app.dto.*;

public interface EventDao {
    List<Event> findAll(String vendorId, String eventId);

    Event findById(String vendorId, String eventId);

    Event lockEvent(String vendorId, String eventId);

    String nextEventId();

    int add(String vendorId, Event event);

    int update(String vendorId, Event event);

    int syncPrimaryArtist(String vendorId, String eventId);

    int delete(String vendorId, String eventId);

    Event lockEventForDelete(String vendorId, String eventId);
    long countEventBookings(String vendorId, String eventId);
    List<String> findArtistImagePaths(String vendorId, String eventId);
    List<String> findPhotoPaths(String vendorId, String eventId);
    void deleteEventChildren(String vendorId, String eventId);
}
