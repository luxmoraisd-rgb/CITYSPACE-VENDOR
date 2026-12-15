package app.service.impl;

import org.springframework.stereotype.Service;

import app.dao.ReviewDao;
import app.dto.OverallVendorRatingDto;
import app.dto.ReviewReplyRequestDto;
import app.dto.VendorReviewResponseDto;
import app.service.ReviewService;

@Service
public class ReviewServiceImpl implements ReviewService {

    private final ReviewDao reviewDao;

    public ReviewServiceImpl(ReviewDao reviewDao) {
        this.reviewDao = reviewDao;
    }

    @Override
    public VendorReviewResponseDto getReviews(String eventId) {
        VendorReviewResponseDto response = new VendorReviewResponseDto();
        response.setVendorDetails(reviewDao.getVendorStoreDetails(eventId));
        response.setCustomerReviews(reviewDao.getReviews(eventId));
        return response;
    }

    @Override
    public void replyToReview(String reviewId, String eventId, ReviewReplyRequestDto requestDto) {
        String reply = requestDto != null ? requestDto.getReplyComment() : null;
        int updated = reviewDao.replyToReview(reviewId, eventId, reply);
        if (updated == 0) {
            throw new IllegalArgumentException("Review not found for reviewId=" + reviewId + ", eventId=" + eventId);
        }
    }

    @Override
    public OverallVendorRatingDto getOverallVendorRating(String vendorId) {
        return reviewDao.getOverallVendorRating(vendorId);
    }
}
