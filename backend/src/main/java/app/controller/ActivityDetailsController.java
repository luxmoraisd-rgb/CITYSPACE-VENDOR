
package app.controller;

import app.dto.ActivityDetailsRequest;
import app.service.ActivityDetailsService;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vendor/profile/activities")
public class ActivityDetailsController {

    private final ActivityDetailsService activityDetailsService;

    public ActivityDetailsController(
            ActivityDetailsService activityDetailsService) {
        this.activityDetailsService = activityDetailsService;
    }

    @PutMapping("/{vendorId}")
    public ResponseEntity<Map<String, String>> updateActivityDetails(
            @PathVariable String vendorId,
            @RequestBody ActivityDetailsRequest request) {

        activityDetailsService.updateActivityDetails(
                vendorId,
                request
        );

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Activity details updated successfully"
                )
        );
    }
}
