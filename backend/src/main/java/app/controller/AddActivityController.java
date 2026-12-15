
package app.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.AddActivityRequest;
import app.dto.AddActivityResponse;
import app.service.AddActivityService;

@RestController
@RequestMapping("/api/activities/add")
public class AddActivityController {

    private final AddActivityService addActivityService;

    public AddActivityController(AddActivityService addActivityService) {
        this.addActivityService = addActivityService;
    }

    // SAVE NEW ACTIVITY
    @PostMapping
    public ResponseEntity<AddActivityResponse> addActivity(
            @RequestBody AddActivityRequest request) {

        return ResponseEntity.ok(
                addActivityService.addActivity(request));
    }

    // GET ACTIVITIES BY VENDOR ID
    @GetMapping("/vendor/{vendorId}")
    public ResponseEntity<List<AddActivityResponse>> getActivitiesByVendorId(
            @PathVariable String vendorId) {

        return ResponseEntity.ok(
                addActivityService.getActivitiesByVendorId(vendorId));
    }

    // GET ACTIVITY BY ID
    @GetMapping("/{activityId}")
    public ResponseEntity<AddActivityResponse> getActivityById(
            @PathVariable String activityId) {

        return ResponseEntity.ok(
                addActivityService.getActivityById(activityId));
    }

    // UPDATE ACTIVITY
    @PutMapping("/{activityId}")
    public ResponseEntity<AddActivityResponse> updateActivity(
            @PathVariable String activityId,
            @RequestBody AddActivityRequest request) {

        return ResponseEntity.ok(
                addActivityService.updateActivity(activityId, request));
    }

    // DELETE ACTIVITY
    @DeleteMapping("/{activityId}")
    public ResponseEntity<String> deleteActivity(
            @PathVariable String activityId) {

        boolean deleted = addActivityService.deleteActivity(activityId);
        if (!deleted) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok("Activity deleted successfully.");
    }
}
