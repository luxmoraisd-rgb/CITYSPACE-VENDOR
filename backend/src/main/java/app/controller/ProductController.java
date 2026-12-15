
package app.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.entity.Product;
import app.service.ProductService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // Create Product
    @PostMapping
    public ResponseEntity<String> createProduct(
            @RequestBody Product product) {

        int result = productService.saveProduct(product);

        if (result > 0) {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Product created successfully");
        }

        return ResponseEntity.badRequest()
                .body("Failed to create product");
    }

    // Get All Products
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    // Get Product By ID
    @GetMapping("/{productId}")
    public ResponseEntity<?> getProductById(
            @PathVariable String productId) {

        Optional<Product> product =
                productService.getProductById(productId);

        if (product.isPresent()) {
            return ResponseEntity.ok(product.get());
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Product not found");
    }

    // Get Products By Vendor ID
    @GetMapping("/vendor/{vendorId}")
    public ResponseEntity<List<Product>> getProductsByVendorId(
            @PathVariable String vendorId) {

        return ResponseEntity.ok(
                productService.getProductsByVendorId(vendorId));
    }

    // Update Product
    @PutMapping("/{productId}")
    public ResponseEntity<String> updateProduct(
            @PathVariable String productId,
            @RequestBody Product product) {

        product.setProductId(productId);

        int result = productService.updateProduct(product);

        if (result > 0) {
            return ResponseEntity.ok("Product updated successfully");
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Product not found");
    }

    // Delete Product
    @DeleteMapping("/{productId}")
    public ResponseEntity<String> deleteProduct(
            @PathVariable String productId) {

        int result = productService.deleteProduct(productId);

        if (result > 0) {
            return ResponseEntity.ok("Product deleted successfully");
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Product not found");
    }
}