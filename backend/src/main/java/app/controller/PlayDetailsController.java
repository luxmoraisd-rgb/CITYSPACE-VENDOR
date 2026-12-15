
package app.controller;

import app.dto.PlayDetailsRequest;
import app.service.PlayDetailsService;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vendor/profile/play")
public class PlayDetailsController {

    private final PlayDetailsService playDetailsService;

    public PlayDetailsController(
            PlayDetailsService playDetailsService) {
        this.playDetailsService = playDetailsService;
    }

    @PutMapping("/{vendorId}")
    public ResponseEntity<Map<String, String>> updatePlayDetails(
            @PathVariable String vendorId,
            @RequestBody PlayDetailsRequest request) {

        playDetailsService.updatePlayDetails(vendorId, request);

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Play details updated successfully"
                )
        );
    }
}

