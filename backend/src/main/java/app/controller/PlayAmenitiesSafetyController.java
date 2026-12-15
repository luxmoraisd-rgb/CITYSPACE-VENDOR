package app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import app.dto.PlayAmenitiesSafetyRequest;
import app.dto.PlayAmenitiesSafetyResponse;
import app.service.PlayAmenitiesSafetyService;

@RestController
@RequestMapping("/api/play/amenities-safety")
public class PlayAmenitiesSafetyController {

    private final PlayAmenitiesSafetyService playAmenitiesSafetyService;

    public PlayAmenitiesSafetyController(
            PlayAmenitiesSafetyService playAmenitiesSafetyService) {
        this.playAmenitiesSafetyService = playAmenitiesSafetyService;
    }

    @PostMapping("/details")
    public ResponseEntity<PlayAmenitiesSafetyResponse> getAmenitiesSafety(
            @RequestParam String vendorId) {

        PlayAmenitiesSafetyResponse response =
                playAmenitiesSafetyService.getAmenitiesSafety(vendorId);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/update")
    public ResponseEntity<String> updateAmenitiesSafety(
            @RequestBody PlayAmenitiesSafetyRequest request) {

        int result =
                playAmenitiesSafetyService.updateAmenitiesSafety(request);

        if (result > 0) {
            return ResponseEntity.ok(
                    "Amenities and safety updated successfully");
        }

        return ResponseEntity.badRequest().body("Vendor not found");
    }
}