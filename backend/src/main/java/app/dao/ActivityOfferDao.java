
package app.dao;

import java.util.List;

import app.dto.ActivityOfferRequest;
import app.dto.ActivityOfferResponse;

public interface ActivityOfferDao {

    ActivityOfferResponse addOffer(ActivityOfferRequest request);

    List<ActivityOfferResponse> getOffersByActivityId(String activityId);

    ActivityOfferResponse getOfferById(Long offerId);

    ActivityOfferResponse updateOffer(
            Long offerId,
            ActivityOfferRequest request);

    boolean deleteOffer(Long offerId);
}
