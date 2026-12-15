
package app.dao;

import java.util.List;

import app.dto.OverallVendorRatingDto;
import app.dto.ReviewResponseDto;
import app.dto.VendorStoreDetailsDto;

public interface ReviewDao {

    VendorStoreDetailsDto getVendorStoreDetails(String eventId);

    List<ReviewResponseDto> getReviews(String eventId);

    int replyToReview(
            String reviewId,
            String eventId,
            String reply
    );

	OverallVendorRatingDto getOverallVendorRating(String vendorId);
}
