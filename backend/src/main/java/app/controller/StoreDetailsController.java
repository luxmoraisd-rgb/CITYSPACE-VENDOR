
package app.controller;

import app.dto.StoreDetailsRequest;
import app.service.StoreDetailsService;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vendor/profile/stores")
@CrossOrigin(originPatterns = "*")
public class StoreDetailsController {

    private final StoreDetailsService storeDetailsService;

    public StoreDetailsController(
            StoreDetailsService storeDetailsService) {
        this.storeDetailsService = storeDetailsService;
    }

    @PutMapping("/{vendorId}")
    public ResponseEntity<Map<String, String>> updateStoreDetails(
            @PathVariable String vendorId,
            @RequestBody StoreDetailsRequest request) {

        storeDetailsService.updateStoreDetails(vendorId, request);

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Store details updated successfully"
                )
        );
    }
}
