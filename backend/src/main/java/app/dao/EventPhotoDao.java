package app.dao;

import java.util.List;
import app.entity.*;
import app.dto.*;

public interface EventPhotoDao {
    List<EventPhoto> findAll(String vendorId, String eventId);

    EventPhoto findById(String vendorId, String eventId, Long photoId);

    int add(String vendorId, EventPhoto entity);

    int update(String vendorId, EventPhoto entity);

    int delete(String vendorId, String eventId, Long photoId);

}

