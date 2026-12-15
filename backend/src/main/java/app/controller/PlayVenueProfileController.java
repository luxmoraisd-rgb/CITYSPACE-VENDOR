
package app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.PlayVenueProfileRequest;
import app.dto.PlayVenueProfileResponse;
import app.service.PlayVenueProfileService;

@RestController
@RequestMapping("/api/play/venue-profile")
public class PlayVenueProfileController {

    private final PlayVenueProfileService service;

    public PlayVenueProfileController(
            PlayVenueProfileService service) {
        this.service = service;
    }

    @PostMapping("/details")
    public ResponseEntity<PlayVenueProfileResponse> getProfile(
            @RequestBody PlayVenueProfileRequest request) {

        return ResponseEntity.ok(
                service.getProfile(request.getVendorId()));
    }

    @PostMapping("/update")
    public ResponseEntity<String> updateProfile(
            @RequestBody PlayVenueProfileRequest request) {

        boolean updated = service.updateProfile(request);

        if (updated) {
            return ResponseEntity.ok(
                    "Play venue profile updated successfully");
        }

        return ResponseEntity.badRequest().body(
                "Play venue profile was not updated");
    }
}
