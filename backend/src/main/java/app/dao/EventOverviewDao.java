package app.dao;

import java.util.List;
import app.entity.*;
import app.dto.*;

public interface EventOverviewDao {
    Long countBookings(String vendorId);

    Long countCategories(String vendorId);

    Long totalCapacity(String vendorId);

    List<WeeklyTicketSalesDto> weeklySales(String vendorId);

    String operatingHours(String vendorId);

}

