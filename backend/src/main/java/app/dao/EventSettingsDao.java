package app.dao;

import java.util.List;
import app.entity.*;
import app.dto.*;

public interface EventSettingsDao {
    EventSettingsDto find(String vendorId);

    String findVendorStatus(String vendorId);

}

