
package app.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.entity.StorePolicy;
import app.service.StorePolicyService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/store-policies")
@RequiredArgsConstructor
public class StorePolicyController {

    private final StorePolicyService storePolicyService;

    @PostMapping
    public ResponseEntity<?> createPolicy(@RequestBody StorePolicy policy) {

        StorePolicy savedPolicy = storePolicyService.createPolicy(policy);

        return ResponseEntity.status(HttpStatus.CREATED).body(savedPolicy);
    }

    @GetMapping
    public ResponseEntity<List<StorePolicy>> getAllPolicies() {

        return ResponseEntity.ok(storePolicyService.getAllPolicies());
    }

    @GetMapping("/{policyId}")
    public ResponseEntity<?> getPolicyById(@PathVariable String policyId) {

        StorePolicy policy = storePolicyService.getPolicyById(policyId);

        if (policy == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(policy);
    }

    @GetMapping("/vendor/{vendorId}")
    public ResponseEntity<List<StorePolicy>> getPoliciesByVendorId(
            @PathVariable String vendorId) {

        return ResponseEntity.ok(
                storePolicyService.getPoliciesByVendorId(vendorId));
    }

    @PutMapping("/{policyId}")
    public ResponseEntity<?> updatePolicy(
            @PathVariable String policyId,
            @RequestBody StorePolicy policy) {

        StorePolicy updatedPolicy =
                storePolicyService.updatePolicy(policyId, policy);

        if (updatedPolicy == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(updatedPolicy);
    }

    @DeleteMapping("/{policyId}")
    public ResponseEntity<?> deletePolicy(@PathVariable String policyId) {

        boolean deleted = storePolicyService.deletePolicy(policyId);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok("Store policy deleted successfully");
    }
}
