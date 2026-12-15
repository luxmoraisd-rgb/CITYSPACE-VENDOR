
package app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.ActivityPoliciesRequest;
import app.dto.ActivityPoliciesResponse;
import app.service.ActivityPoliciesService;

@RestController
@RequestMapping("/api/activities/policies")
public class ActivityPoliciesController {

    private final ActivityPoliciesService activityPoliciesService;

    public ActivityPoliciesController(
            ActivityPoliciesService activityPoliciesService) {
        this.activityPoliciesService = activityPoliciesService;
    }

    // SAVE ACTIVITY POLICIES
    @PostMapping("/save")
    public ResponseEntity<ActivityPoliciesResponse> savePolicies(
            @RequestBody ActivityPoliciesRequest request) {

        return ResponseEntity.ok(
                activityPoliciesService.savePolicies(request));
    }

    // GET ACTIVITY POLICIES
    @GetMapping("/{activityId}")
    public ResponseEntity<ActivityPoliciesResponse> getPolicies(
            @PathVariable String activityId) {

        ActivityPoliciesResponse response =
                activityPoliciesService.getPoliciesByActivityId(activityId);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }
}
