package app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import app.dto.PlayOperatingHoursRequest;
import app.dto.PlayOperatingHoursResponse;
import app.service.PlayOperatingHoursService;

@RestController
@RequestMapping("/api/play/operating-hours")
public class PlayOperatingHoursController {

    private final PlayOperatingHoursService playOperatingHoursService;

    public PlayOperatingHoursController(
            PlayOperatingHoursService playOperatingHoursService) {

        this.playOperatingHoursService = playOperatingHoursService;
    }

    @PostMapping("/details")
    public ResponseEntity<PlayOperatingHoursResponse> getOperatingHours(
            @RequestParam String vendorId) {

        PlayOperatingHoursResponse response =
                playOperatingHoursService.getOperatingHours(vendorId);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/update")
    public ResponseEntity<String> updateOperatingHours(
            @RequestBody PlayOperatingHoursRequest request) {

        int result =
                playOperatingHoursService.updateOperatingHours(request);

        if (result > 0) {
            return ResponseEntity.ok(
                    "Operating hours updated successfully");
        }

        return ResponseEntity.badRequest().body("Vendor not found");
    }
}