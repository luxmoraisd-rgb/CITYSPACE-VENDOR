package app.dao;

import java.util.List;
import app.entity.*;
import app.dto.*;

public interface EventGuidelinesDao {
    EventGuidelines find(String vendorId, String eventId);

    int save(String vendorId, EventGuidelines entity);

}

