
package app.service;

import app.dto.OverallVendorRatingDto;
import app.dto.ReviewReplyRequestDto;
import app.dto.VendorReviewResponseDto;

public interface ReviewService {

    VendorReviewResponseDto getReviews(String eventId);

    void replyToReview(
            String reviewId,
            String eventId,
            ReviewReplyRequestDto requestDto
    );
    
    OverallVendorRatingDto getOverallVendorRating(String vendorId);
    
}
