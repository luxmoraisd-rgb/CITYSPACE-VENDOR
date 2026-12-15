
package app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.entity.StoreOverviewResponse;
import app.service.StoreOverviewService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/store-overview")
@RequiredArgsConstructor
public class StoreOverviewController {

    private final StoreOverviewService storeOverviewService;

    @GetMapping("/{vendorId}")
    public ResponseEntity<StoreOverviewResponse> getStoreOverview(
            @PathVariable String vendorId) {

        StoreOverviewResponse response =
                storeOverviewService.getStoreOverview(vendorId);

        if (response == null || response.getStoreName() == null) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(response);
    }
}
