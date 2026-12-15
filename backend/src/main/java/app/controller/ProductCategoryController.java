
package app.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.entity.ProductCategory;
import app.service.ProductCategoryService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/product-categories")
@RequiredArgsConstructor
public class ProductCategoryController {

    private final ProductCategoryService productCategoryService;

    // Create Category
    @PostMapping
    public ResponseEntity<String> createCategory(
            @RequestBody ProductCategory category) {

        int result = productCategoryService.saveCategory(category);

        if (result > 0) {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Product category created successfully");
        }

        return ResponseEntity.badRequest()
                .body("Failed to create product category");
    }

    // Get All Categories
    @GetMapping
    public ResponseEntity<List<ProductCategory>> getAllCategories() {
        return ResponseEntity.ok(
                productCategoryService.getAllCategories());
    }

    // Get Category By ID
    @GetMapping("/{categoryId}")
    public ResponseEntity<?> getCategoryById(
            @PathVariable String categoryId) {

        Optional<ProductCategory> category =
                productCategoryService.getCategoryById(categoryId);

        if (category.isPresent()) {
            return ResponseEntity.ok(category.get());
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Product category not found");
    }

    // Get Categories By Vendor ID
    @GetMapping("/vendor/{vendorId}")
    public ResponseEntity<List<ProductCategory>> getCategoriesByVendorId(
            @PathVariable String vendorId) {

        return ResponseEntity.ok(
                productCategoryService.getCategoriesByVendorId(vendorId));
    }

    // Update Category
    @PutMapping("/{categoryId}")
    public ResponseEntity<String> updateCategory(
            @PathVariable String categoryId,
            @RequestBody ProductCategory category) {

        category.setCategoryId(categoryId);

        int result = productCategoryService.updateCategory(category);

        if (result > 0) {
            return ResponseEntity.ok(
                    "Product category updated successfully");
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Product category not found");
    }

    // Delete Category
    @DeleteMapping("/{categoryId}")
    public ResponseEntity<String> deleteCategory(
            @PathVariable String categoryId) {

        int result = productCategoryService.deleteCategory(categoryId);

        if (result > 0) {
            return ResponseEntity.ok(
                    "Product category deleted successfully");
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Product category not found");
    }
}