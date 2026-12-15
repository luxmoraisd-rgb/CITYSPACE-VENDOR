package app.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.EventCategoryRequest;
import app.dto.EventCategoryResponse;
import app.service.EventCategoryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/event-categories")
public class EventCategoryController {

    @Autowired
    private EventCategoryService eventCategoryService;

    // CREATE EVENT CATEGORY
    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<EventCategoryResponse> createCategory(
            @Valid @ModelAttribute EventCategoryRequest request) {

        EventCategoryResponse response =
                eventCategoryService.createCategory(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET EVENT CATEGORIES BY VENDOR
    @GetMapping("/vendor/{vendorId}")
    public ResponseEntity<List<EventCategoryResponse>> getCategoriesByVendor(
            @PathVariable String vendorId) {

        return ResponseEntity.ok(
                eventCategoryService.getCategoriesByVendor(vendorId));
    }

    // UPDATE EVENT CATEGORY
    @PutMapping(value = "/{categoryId}", consumes = "multipart/form-data")
    public ResponseEntity<EventCategoryResponse> updateCategory(
            @PathVariable String categoryId,
            @Valid @ModelAttribute EventCategoryRequest request) {

        return ResponseEntity.ok(
                eventCategoryService.updateCategory(categoryId, request));
    }

    // DELETE EVENT CATEGORY
    @DeleteMapping("/{categoryId}")
    public ResponseEntity<String> deleteCategory(
            @PathVariable String categoryId) {

        return ResponseEntity.ok(
                eventCategoryService.deleteCategory(
                        categoryId));
    }
}