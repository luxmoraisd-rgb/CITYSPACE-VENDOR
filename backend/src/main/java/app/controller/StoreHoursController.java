
package app.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.entity.StoreHours;
import app.service.StoreHoursService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/store-hours")
@RequiredArgsConstructor
public class StoreHoursController {

    private final StoreHoursService storeHoursService;

    // Save or Update Store Hours
    @PostMapping("/{vendorId}")
    public ResponseEntity<String> saveOrUpdateHours(
            @PathVariable String vendorId,
            @RequestBody List<StoreHours> hoursList) {

        for (StoreHours hours : hoursList) {
            hours.setVendorId(vendorId);
            storeHoursService.saveOrUpdateHours(hours);
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Store hours saved successfully");
    }

    // Get Store Hours By Vendor ID
    @GetMapping("/{vendorId}")
    public ResponseEntity<List<StoreHours>> getStoreHours(
            @PathVariable String vendorId) {

        return ResponseEntity.ok(
                storeHoursService.getStoreHours(vendorId));
    }

    // Delete Store Hours By Vendor ID
    @DeleteMapping("/{vendorId}")
    public ResponseEntity<String> deleteStoreHours(
            @PathVariable String vendorId) {

        int result = storeHoursService.deleteStoreHours(vendorId);

        if (result > 0) {
            return ResponseEntity.ok(
                    "Store hours deleted successfully");
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Store hours not found");
    }
}