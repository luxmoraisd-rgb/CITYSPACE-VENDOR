package app.service;

import java.util.List;
import app.dto.*;

public interface EventOverviewService {
    EventOverviewDto list(String vendorId);
}

