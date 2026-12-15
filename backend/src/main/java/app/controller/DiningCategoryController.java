package app.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.dto.DiningCategoryRequest;
import app.dto.DiningCategoryResponse;
import app.service.DiningCategoryService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/dining-categories")
public class DiningCategoryController {

    @Autowired
    private DiningCategoryService diningCategoryService;

    // 1. CREATE DINING CATEGORY
    @PostMapping(consumes = "multipart/form-data")
    public ResponseEntity<DiningCategoryResponse> createCategory(
            @Valid @ModelAttribute DiningCategoryRequest request) {

        DiningCategoryResponse response =
                diningCategoryService.createCategory(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // 2. GET CATEGORIES BY VENDOR
    @GetMapping("/vendor/{vendorId}")
    public ResponseEntity<?> getCategoriesByVendor(
            @PathVariable String vendorId) {

        List<DiningCategoryResponse> response =
                diningCategoryService.getCategoriesByVendor(vendorId);

        return ResponseEntity.ok(response);
    }

    // 3. UPDATE DINING CATEGORY
    @PutMapping(value = "/{categoryId}", consumes = "multipart/form-data")
    public ResponseEntity<DiningCategoryResponse> updateCategory(
            @PathVariable String categoryId,
            @Valid @ModelAttribute DiningCategoryRequest request) {

        DiningCategoryResponse response =
                diningCategoryService.updateCategory(categoryId, request);

        return ResponseEntity.ok(response);
    }

    // 4. DELETE DINING CATEGORY
    @DeleteMapping("/{categoryId}")
    public ResponseEntity<String> deleteCategory(
            @PathVariable String categoryId) {

        String response =
                diningCategoryService.deleteCategory(categoryId);

        return ResponseEntity.ok(response);
    }
}

