
package app.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.dto.ActivitySlotRequest;
import app.dto.ActivitySlotResponse;
import app.service.ActivitySlotService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/activities/slots")
public class ActivitySlotController {

    private final ActivitySlotService activitySlotService;

    public ActivitySlotController(ActivitySlotService activitySlotService) {
        this.activitySlotService = activitySlotService;
    }

    // ADD ACTIVITY SLOT
    @PostMapping
    public ResponseEntity<ActivitySlotResponse> addSlot(
            @Valid @RequestBody ActivitySlotRequest request) {

        ActivitySlotResponse response =
                activitySlotService.addSlot(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET ALL SLOTS FOR AN ACTIVITY
    @GetMapping("/activity/{activityId}")
    public ResponseEntity<List<ActivitySlotResponse>> getSlotsByActivityId(
            @PathVariable String activityId) {

        return ResponseEntity.ok(
                activitySlotService.getSlotsByActivityId(activityId));
    }

    // GET SLOT BY SLOT ID
    @GetMapping("/{slotId}")
    public ResponseEntity<ActivitySlotResponse> getSlotById(
            @PathVariable String slotId) {

        return ResponseEntity.ok(
                activitySlotService.getSlotById(slotId));
    }

    // UPDATE SLOT
    @PutMapping("/{slotId}")
    public ResponseEntity<ActivitySlotResponse> updateSlot(
            @PathVariable String slotId,
            @Valid @RequestBody ActivitySlotRequest request) {

        return ResponseEntity.ok(
                activitySlotService.updateSlot(slotId, request));
    }

    // DELETE SLOT
    @DeleteMapping("/{slotId}")
    public ResponseEntity<String> deleteSlot(
            @PathVariable String slotId) {

        boolean deleted = activitySlotService.deleteSlot(slotId);
        if (!deleted) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok("Activity slot deleted successfully.");
    }
}
