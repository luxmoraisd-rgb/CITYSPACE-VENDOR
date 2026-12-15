
package app.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.ActivityOfferRequest;
import app.dto.ActivityOfferResponse;
import app.service.ActivityOfferService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/activities/offers")
public class ActivityOfferController {

    private final ActivityOfferService activityOfferService;

    public ActivityOfferController(
            ActivityOfferService activityOfferService) {
        this.activityOfferService = activityOfferService;
    }

    // ADD OFFER
    @PostMapping
    public ResponseEntity<ActivityOfferResponse> addOffer(
            @Valid @RequestBody ActivityOfferRequest request) {

        ActivityOfferResponse response =
                activityOfferService.addOffer(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET ALL OFFERS FOR AN ACTIVITY
    @GetMapping("/activity/{activityId}")
    public ResponseEntity<List<ActivityOfferResponse>> getOffersByActivityId(
            @PathVariable String activityId) {

        List<ActivityOfferResponse> response =
                activityOfferService.getOffersByActivityId(activityId);

        return ResponseEntity.ok(response);
    }

    // GET OFFER BY OFFER ID
    @GetMapping("/{offerId}")
    public ResponseEntity<ActivityOfferResponse> getOfferById(
            @PathVariable Long offerId) {

        ActivityOfferResponse response =
                activityOfferService.getOfferById(offerId);

        if (response == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(response);
    }

    // UPDATE OFFER
    @PutMapping("/{offerId}")
    public ResponseEntity<ActivityOfferResponse> updateOffer(
            @PathVariable Long offerId,
            @Valid @RequestBody ActivityOfferRequest request) {

        ActivityOfferResponse response =
                activityOfferService.updateOffer(offerId, request);

        return ResponseEntity.ok(response);
    }

    // DELETE OFFER
    @DeleteMapping("/{offerId}")
    public ResponseEntity<String> deleteOffer(
            @PathVariable Long offerId) {

        boolean deleted =
                activityOfferService.deleteOffer(offerId);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok("Offer deleted successfully.");
    }
}
