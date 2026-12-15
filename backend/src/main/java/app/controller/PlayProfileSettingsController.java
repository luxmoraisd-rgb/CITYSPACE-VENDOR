package app.controller;

import java.util.Map;

import app.dto.PlayProfileSettingsRequest;
import app.dto.PlayProfileSettingsResponse;
import app.service.PlayProfileSettingsService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/play/profile-settings")
public class PlayProfileSettingsController {

    private final PlayProfileSettingsService service;

    public PlayProfileSettingsController(
            PlayProfileSettingsService service) {
        this.service = service;
    }

    @PostMapping("/details")
    public ResponseEntity<?> getProfileSettings(
            @RequestBody PlayProfileSettingsRequest request) {

        try {

            PlayProfileSettingsResponse response =
                    service.getProfileSettings(request.getVendorId());

            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", e.getMessage()));
        }
    }
}