package app.service;

import app.dto.DiningDetailsRequest;
import app.entity.DiningDetails;

public interface DiningDetailsService {

    DiningDetails getDiningDetails(String vendorId);

    boolean updateDiningDetails(
            String vendorId,
            DiningDetailsRequest request
    );
}
