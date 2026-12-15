
package app.controller;

import app.dto.DiningDetailsRequest;
import app.entity.DiningDetails;
import app.service.DiningDetailsService;

import java.util.Map;
	
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/vendor/profile/dining")
public class DiningDetailsController {

    private final DiningDetailsService diningDetailsService;

    public DiningDetailsController(
            DiningDetailsService diningDetailsService) {

        this.diningDetailsService = diningDetailsService;
    }

    @org.springframework.web.bind.annotation.GetMapping("/{vendorId}")
    public ResponseEntity<?> getDiningDetails(@PathVariable String vendorId) {
        DiningDetails details = diningDetailsService.getDiningDetails(vendorId);
        return details == null
                ? ResponseEntity.noContent().build()
                : ResponseEntity.ok(details);
    }

    @PutMapping("/{vendorId}")
    public ResponseEntity<Map<String, String>> updateDiningDetails(
            @PathVariable String vendorId,
            @RequestBody DiningDetailsRequest request) {

        diningDetailsService.updateDiningDetails(
                vendorId, request);

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Dining details updated successfully"
                )
        );
    }
}

