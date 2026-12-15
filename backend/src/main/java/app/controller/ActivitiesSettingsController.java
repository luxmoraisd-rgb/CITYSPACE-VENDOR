
package app.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.dto.ActivitiesSettingsResponse;
import app.service.ActivitiesSettingsService;

@RestController
@RequestMapping("/api/activities/settings")
public class ActivitiesSettingsController {

    private final ActivitiesSettingsService activitiesSettingsService;

    public ActivitiesSettingsController(
            ActivitiesSettingsService activitiesSettingsService) {

        this.activitiesSettingsService = activitiesSettingsService;
    }

    @GetMapping("/{vendorCategoryId}")
    public ResponseEntity<ActivitiesSettingsResponse> getActivitiesSettings(
            @PathVariable Long vendorCategoryId) {

        if (vendorCategoryId == null || vendorCategoryId <= 0) {
            return ResponseEntity.badRequest().build();
        }

        ActivitiesSettingsResponse response =
                activitiesSettingsService.getActivitiesSettings(
                        vendorCategoryId
                );

        if (response == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        return ResponseEntity.ok(response);
    }
}
