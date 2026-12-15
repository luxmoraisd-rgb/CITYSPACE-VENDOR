
package app.service;

import java.util.List;

import app.dto.ActivityOfferRequest;
import app.dto.ActivityOfferResponse;

public interface ActivityOfferService {

    ActivityOfferResponse addOffer(ActivityOfferRequest request);

    List<ActivityOfferResponse> getOffersByActivityId(String activityId);

    ActivityOfferResponse getOfferById(Long offerId);

    ActivityOfferResponse updateOffer(
            Long offerId,
            ActivityOfferRequest request);

    boolean deleteOffer(Long offerId);
}
