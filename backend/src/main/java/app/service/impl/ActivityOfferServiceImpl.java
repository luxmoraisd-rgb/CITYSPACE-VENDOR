
package app.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.ActivityOfferDao;
import app.dto.ActivityOfferRequest;
import app.dto.ActivityOfferResponse;
import app.service.ActivityOfferService;

@Service
public class ActivityOfferServiceImpl implements ActivityOfferService {

    private final ActivityOfferDao activityOfferDao;

    public ActivityOfferServiceImpl(ActivityOfferDao activityOfferDao) {
        this.activityOfferDao = activityOfferDao;
    }

    // ADD OFFER
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ActivityOfferResponse addOffer(ActivityOfferRequest request) {

        validateRequest(request);

        return activityOfferDao.addOffer(request);
    }

    // GET ALL OFFERS BY ACTIVITY ID
    @Override
    public List<ActivityOfferResponse> getOffersByActivityId(
            String activityId) {

        validateActivityId(activityId);

        return activityOfferDao.getOffersByActivityId(activityId);
    }

    // GET OFFER BY OFFER ID
    @Override
    public ActivityOfferResponse getOfferById(Long offerId) {

        validateOfferId(offerId);

        return activityOfferDao.getOfferById(offerId);
    }

    // UPDATE OFFER
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ActivityOfferResponse updateOffer(
            Long offerId,
            ActivityOfferRequest request) {

        validateOfferId(offerId);
        validateRequest(request);

        ActivityOfferResponse response =
                activityOfferDao.updateOffer(offerId, request);

        if (response == null) {
            throw new IllegalArgumentException(
                    "Offer not found for the given offer ID and activity ID.");
        }

        return response;
    }

    // DELETE OFFER
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteOffer(Long offerId) {

        validateOfferId(offerId);

        return activityOfferDao.deleteOffer(offerId);
    }

    // VALIDATE OFFER REQUEST
    private void validateRequest(ActivityOfferRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Offer request cannot be empty.");
        }

        validateActivityId(request.getActivityId());

        if (request.getOfferTitle() == null
                || request.getOfferTitle().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Offer title is required.");
        }

        if (request.getStartDate() == null) {
            throw new IllegalArgumentException(
                    "Start date is required.");
        }

        if (request.getEndDate() == null) {
            throw new IllegalArgumentException(
                    "End date is required.");
        }

        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new IllegalArgumentException(
                    "End date cannot be before start date.");
        }

        if (request.getSlotsLeft() != null
                && request.getSlotsLeft() < 0) {
            throw new IllegalArgumentException(
                    "Slots left cannot be negative.");
        }

        if (request.getStatus() == null
                || request.getStatus().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Offer status is required.");
        }
    }

    // VALIDATE ACTIVITY ID
    private void validateActivityId(String activityId) {

        if (activityId == null || activityId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Activity ID is required.");
        }
    }

    // VALIDATE OFFER ID
    private void validateOfferId(Long offerId) {

        if (offerId == null || offerId <= 0) {
            throw new IllegalArgumentException(
                    "Offer ID must be a valid positive number.");
        }
    }
}
