
package app.controller;

import java.util.List;
import java.util.Optional;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.entity.StoreRegistration;
import app.service.StoreRegistrationService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/stores")
@RequiredArgsConstructor
public class StoreRegistrationController {

    private final StoreRegistrationService storeService;

    // 1. Create Store
    @PostMapping
    public ResponseEntity<String> createStore(
            @Valid @RequestBody StoreRegistration store) {

        int result = storeService.saveStore(store);

        if (result > 0) {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body("Store registered successfully");
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Store registration failed");
    }

    // 2. Get All Stores
    @GetMapping
    public ResponseEntity<List<StoreRegistration>> getAllStores() {

        List<StoreRegistration> stores = storeService.getAllStores();

        return ResponseEntity.ok(stores);
    }

    // 3. Get Store By Vendor ID
    @GetMapping("/{vendorId}")
    public ResponseEntity<StoreRegistration> getStoreByVendorId(
            @PathVariable String vendorId) {

        Optional<StoreRegistration> store =
                storeService.getStoreByVendorId(vendorId);

        return store.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    // 4. Update Store
    @PutMapping("/{vendorId}")
    public ResponseEntity<String> updateStore(
            @PathVariable String vendorId,
            @Valid @RequestBody StoreRegistration store) {

        Optional<StoreRegistration> existingStore =
                storeService.getStoreByVendorId(vendorId);

        if (existingStore.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        store.setVendorId(vendorId);

        int result = storeService.updateStore(store);

        if (result > 0) {
            return ResponseEntity.ok("Store updated successfully");
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Store update failed");
    }

    // 5. Delete Store
    @DeleteMapping("/{vendorId}")
    public ResponseEntity<String> deleteStore(
            @PathVariable String vendorId) {

        int result = storeService.deleteStore(vendorId);

        if (result > 0) {
            return ResponseEntity.ok("Store deleted successfully");
        }

        return ResponseEntity.notFound().build();
    }
}
