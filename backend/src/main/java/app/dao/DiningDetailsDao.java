package app.dao;

import app.dto.DiningDetailsRequest;
import app.entity.DiningDetails;

public interface DiningDetailsDao {

    DiningDetails getDiningDetails(String vendorId);

    int updateDiningDetails(
            String vendorId,
            DiningDetailsRequest request
    );

    int insertDiningDetails(
            String vendorId,
            DiningDetailsRequest request
    );
}
