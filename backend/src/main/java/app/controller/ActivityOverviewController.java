
package app.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.dto.ActivityOverviewRequest;
import app.dto.ActivityOverviewResponse;
import app.service.ActivityOverviewService;

@RestController
@RequestMapping("/api/activities/overview")
public class ActivityOverviewController {

    private final ActivityOverviewService activityOverviewService;

    public ActivityOverviewController(
            ActivityOverviewService activityOverviewService) {

        this.activityOverviewService = activityOverviewService;
    }

    // GET API - Retrieve all activity overviews
    @GetMapping
    public ResponseEntity<List<ActivityOverviewResponse>> getAllActivityOverviews() {

        return ResponseEntity.ok(
                activityOverviewService.getAllActivityOverviews()
        );
    }

    // POST API - Search activity overview by activity ID
    @PostMapping("/search")
    public ResponseEntity<ActivityOverviewResponse> searchActivityOverview(
            @RequestBody ActivityOverviewRequest request) {

        if (request.getActivityId() == null
                || request.getActivityId().isBlank()) {
            throw new IllegalArgumentException("Activity ID is required.");
        }

        return ResponseEntity.ok(
                activityOverviewService.getActivityOverview(
                        request.getActivityId()
                )
        );
    }
}
