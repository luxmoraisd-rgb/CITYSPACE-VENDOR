
package app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import app.dto.OverallVendorRatingDto;
import app.dto.ReviewReplyRequestDto;
import app.dto.VendorReviewResponseDto;
import app.service.ReviewService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/vendor/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // GET Vendor Store Details and Customer Reviews
    @GetMapping
    public ResponseEntity<VendorReviewResponseDto> getReviews(
            @RequestParam("eventId") String eventId) {

        return ResponseEntity.ok(
                reviewService.getReviews(eventId)
        );
    }

    // PUT Reply to Customer Review
    @PutMapping("/{reviewId}/reply")
    public ResponseEntity<String> replyToReview(
            @PathVariable("reviewId") String reviewId,
            @RequestParam("eventId") String eventId,
            @Valid @RequestBody ReviewReplyRequestDto requestDto) {

        reviewService.replyToReview(reviewId,eventId,requestDto);

        return ResponseEntity.ok(
                "Reply submitted successfully"
        );
    }
    @GetMapping("/overall-rating")
    public ResponseEntity<OverallVendorRatingDto> getOverallVendorRating(
            @RequestParam String id) {

        return ResponseEntity.ok(
                reviewService.getOverallVendorRating(id)
        );
    }
}
