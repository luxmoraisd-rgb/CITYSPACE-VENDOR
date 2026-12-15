
package app.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.dto.ActivityListingRequest;
import app.dto.ActivityListingResponse;
import app.service.ActivityListingService;

@RestController
@RequestMapping("/api/activities/listing")
public class ActivityListingController {

    private final ActivityListingService activityListingService;

    public ActivityListingController(
            ActivityListingService activityListingService) {

        this.activityListingService = activityListingService;
    }

    // GET - Retrieve all activities
    @GetMapping
    public ResponseEntity<List<ActivityListingResponse>> getAllActivities() {

        return ResponseEntity.ok(
                activityListingService.getAllActivities()
        );
    }

    // POST - Search activities
    @PostMapping("/search")
    public ResponseEntity<List<ActivityListingResponse>> searchActivities(
            @RequestBody ActivityListingRequest request) {

        return ResponseEntity.ok(
                activityListingService.searchActivities(request)
        );
    }
}
