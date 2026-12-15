package app.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.ActivityTicketCategoryRequest;
import app.dto.ActivityTicketCategoryResponse;
import app.service.ActivityTicketCategoryService;

@RestController
@RequestMapping("/api/activities/ticket-categories")
public class ActivityTicketCategoryController {

    private final ActivityTicketCategoryService service;

    public ActivityTicketCategoryController(
            ActivityTicketCategoryService service) {

        this.service = service;
    }

    @GetMapping
    public ResponseEntity<List<ActivityTicketCategoryResponse>>
            getAllTicketCategories() {

        return ResponseEntity.ok(
                service.getAllTicketCategories());
    }

    @GetMapping("/activity/{activityId}")
    public ResponseEntity<List<ActivityTicketCategoryResponse>>
            getTicketCategoriesByActivityId(
                    @PathVariable String activityId) {

        return ResponseEntity.ok(
                service.getTicketCategoriesByActivityId(activityId));
    }

    @PostMapping
    public ResponseEntity<ActivityTicketCategoryResponse>
            createTicketCategory(
                    @Valid @RequestBody ActivityTicketCategoryRequest request) {

        ActivityTicketCategoryResponse response =
                service.createTicketCategory(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ActivityTicketCategoryResponse> updateTicketCategory(
            @PathVariable String id,
            @Valid @RequestBody ActivityTicketCategoryRequest request) {

        return ResponseEntity.ok(service.updateTicketCategory(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTicketCategory(@PathVariable String id) {

        if (!service.deleteTicketCategory(id)) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok("Activity ticket category deleted successfully.");
    }
}