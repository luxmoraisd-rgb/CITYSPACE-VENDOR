
package app.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.dto.ActivityWorkingHoursRequest;
import app.dto.ActivityWorkingHoursResponse;
import app.service.ActivityWorkingHoursService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/activities/working-hours")
public class ActivityWorkingHoursController {

    private final ActivityWorkingHoursService workingHoursService;

    public ActivityWorkingHoursController(
            ActivityWorkingHoursService workingHoursService) {
        this.workingHoursService = workingHoursService;
    }

    // SAVE OR UPDATE WEEKLY WORKING HOURS
    @PostMapping("/{activityId}")
    public ResponseEntity<List<ActivityWorkingHoursResponse>>
            saveWorkingHours(
                    @PathVariable String activityId,
                    @Valid @RequestBody
                    List<ActivityWorkingHoursRequest> requests) {

        return ResponseEntity.ok(
                workingHoursService.saveWorkingHours(
                        activityId, requests));
    }

    // GET WEEKLY WORKING HOURS
    @GetMapping("/{activityId}")
    public ResponseEntity<List<ActivityWorkingHoursResponse>>
            getWorkingHours(
                    @PathVariable String activityId) {

        return ResponseEntity.ok(
                workingHoursService.getWorkingHours(activityId));
    }
}
