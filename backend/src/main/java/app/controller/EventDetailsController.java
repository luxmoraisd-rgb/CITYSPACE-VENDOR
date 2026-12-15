
package app.controller;

import app.dto.EventDetailsRequest;
import app.service.EventDetailsService;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vendor/profile/events")
public class EventDetailsController {

    private final EventDetailsService eventDetailsService;

    public EventDetailsController(
            EventDetailsService eventDetailsService) {
        this.eventDetailsService = eventDetailsService;
    }

    @PutMapping("/{vendorId}")
    public ResponseEntity<Map<String, String>> updateEventDetails(
            @PathVariable String vendorId,
            @RequestBody EventDetailsRequest request) {

        eventDetailsService.updateEventDetails(vendorId, request);

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Event details updated successfully"
                )
        );
    }
}
