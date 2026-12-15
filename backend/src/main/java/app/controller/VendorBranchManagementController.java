
package app.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import app.dto.BranchRequest;
import app.dto.BranchResponse;
import app.dto.BranchSpecialHoursRequest;
import app.dto.BranchSpecialHoursResponse;
import app.dto.BranchLocationRequest;
import app.dto.BranchTimingsRequest;
import app.dto.BranchTimingResponse;
import app.dto.BranchStatusRequest;
import app.dto.BranchStatusResponse;

import app.service.VendorBranchManagementService;

@RestController
@RequestMapping("/api/vendor")
public class VendorBranchManagementController {

    @Autowired
    private VendorBranchManagementService vendorBranchManagementService;


    // ==========================================
    // 1. CREATE NEW BRANCH
    // ==========================================

    @PostMapping("/branchregister")
    public ResponseEntity<String> createBranch(
            @Valid @RequestBody BranchRequest request) {

        String response =
                vendorBranchManagementService.createBranch(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    // ==========================================
    // 2. GET BRANCH BY BRANCH ID
    // ==========================================

    @GetMapping("/branch/{branchId}")
    public ResponseEntity<BranchResponse> getBranchById(
            @PathVariable String branchId,
            @RequestParam String vendorId) {

        BranchResponse response =
                vendorBranchManagementService.getBranchById(
                        branchId,
                        vendorId);

        return ResponseEntity.ok(response);
    }


    // ==========================================
    // 3. GET ALL BRANCHES BELONGING TO A VENDOR
    // ==========================================

    @GetMapping("/branches")
    public ResponseEntity<List<BranchResponse>> getBranchesByVendor(
            @RequestParam String vendorId) {

        List<BranchResponse> response =
                vendorBranchManagementService.getBranchesByVendor(
                        vendorId);

        return ResponseEntity.ok(response);
    }


    // ==========================================
    // 4. UPDATE BRANCH DETAILS
    // ==========================================

    @PutMapping("/branch/{branchId}")
    public ResponseEntity<String> updateBranch(
            @PathVariable String branchId,
            @RequestParam String vendorId,
            @Valid @RequestBody BranchRequest request) {

        String response =
                vendorBranchManagementService.updateBranch(
                        branchId,
                        vendorId,
                        request);

        return ResponseEntity.ok(response);
    }


    // ==========================================
    // 5. UPDATE BRANCH LOCATION
    // ==========================================

    @PutMapping("/branch/{branchId}/location")
    public ResponseEntity<String> updateBranchLocation(
            @PathVariable String branchId,
            @RequestParam String vendorId,
            @Valid @RequestBody BranchLocationRequest request) {

        String response =
                vendorBranchManagementService.updateBranchLocation(
                        branchId,
                        vendorId,
                        request);

        return ResponseEntity.ok(response);
    }


    // ==========================================
    // 6. CREATE INITIAL BRANCH TIMINGS
    // ==========================================

    @PostMapping("/branch/{branchId}/timings")
    public ResponseEntity<String> createBranchTimings(
            @PathVariable String branchId,
            @RequestParam String vendorId,
            @Valid @RequestBody BranchTimingsRequest request) {

        vendorBranchManagementService.createBranchTimings(
                branchId,
                vendorId,
                request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Branch timings created successfully");
    }


    // ==========================================
    // 7. UPDATE BRANCH TIMINGS
    // ==========================================

    @PutMapping("/branch/{branchId}/timings")
    public ResponseEntity<String> updateBranchTimings(
            @PathVariable String branchId,
            @RequestParam String vendorId,
            @Valid @RequestBody BranchTimingsRequest request) {

        vendorBranchManagementService.updateBranchTimings(
                branchId,
                vendorId,
                request);

        return ResponseEntity.ok(
                "Branch timings updated successfully");
    }


    // ==========================================
    // 8. GET BRANCH TIMINGS
    // ==========================================

    @GetMapping("/branch/{branchId}/timings")
    public ResponseEntity<List<BranchTimingResponse>> getBranchTimings(
            @PathVariable String branchId,
            @RequestParam String vendorId) {

        List<BranchTimingResponse> response =
                vendorBranchManagementService.getBranchTimings(
                        branchId,
                        vendorId);

        return ResponseEntity.ok(response);
    }


    // ==========================================
    // 9. UPDATE BRANCH OPERATIONAL STATUS
    // ==========================================

    @PutMapping("/branch/{branchId}/status")
    public ResponseEntity<BranchStatusResponse> updateBranchStatus(
            @PathVariable String branchId,
            @RequestParam String vendorId,
            @Valid @RequestBody BranchStatusRequest request) {

        BranchStatusResponse response =
                vendorBranchManagementService.updateBranchStatus(
                        branchId,
                        vendorId,
                        request);

        return ResponseEntity.ok(response);
    }


    // ==========================================
    // 10. GET BRANCH OPERATIONAL STATUS
    // ==========================================

    @GetMapping("/branch/{branchId}/status")
    public ResponseEntity<BranchStatusResponse> getBranchStatus(
            @PathVariable String branchId,
            @RequestParam String vendorId) {

        BranchStatusResponse response =
                vendorBranchManagementService.getBranchStatus(
                        branchId,
                        vendorId);

        return ResponseEntity.ok(response);
    }


    // ==========================================
    // 11. CREATE SPECIAL HOURS
    // ==========================================

    @PostMapping("/branch/{branchId}/special-hours")
    public ResponseEntity<BranchSpecialHoursResponse> createSpecialHours(
            @PathVariable String branchId,
            @RequestParam String vendorId,
            @Valid @RequestBody BranchSpecialHoursRequest request) {

        BranchSpecialHoursResponse response =
                vendorBranchManagementService.createSpecialHours(
                        branchId,
                        vendorId,
                        request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    // ==========================================
    // 12. GET ALL SPECIAL HOURS
    // ==========================================

    @GetMapping("/branch/{branchId}/special-hours")
    public ResponseEntity<List<BranchSpecialHoursResponse>> getSpecialHours(
            @PathVariable String branchId,
            @RequestParam String vendorId) {

        List<BranchSpecialHoursResponse> response =
                vendorBranchManagementService.getSpecialHours(
                        branchId,
                        vendorId);

        return ResponseEntity.ok(response);
    }


    // ==========================================
    // 13. UPDATE SPECIAL HOURS
    // ==========================================

    @PutMapping("/branch/{branchId}/special-hours/{specialHoursId}")
    public ResponseEntity<BranchSpecialHoursResponse> updateSpecialHours(
            @PathVariable String branchId,
            @PathVariable String specialHoursId,
            @RequestParam String vendorId,
            @Valid @RequestBody BranchSpecialHoursRequest request) {

        BranchSpecialHoursResponse response =
                vendorBranchManagementService.updateSpecialHours(
                        branchId,
                        vendorId,
                        specialHoursId,
                        request);

        return ResponseEntity.ok(response);
    }


    // ==========================================
    // 14. DELETE SPECIAL HOURS
    // ==========================================

    @DeleteMapping("/branch/{branchId}/special-hours/{specialHoursId}")
    public ResponseEntity<String> deleteSpecialHours(
            @PathVariable String branchId,
            @PathVariable String specialHoursId,
            @RequestParam String vendorId) {

        vendorBranchManagementService.deleteSpecialHours(
                branchId,
                vendorId,
                specialHoursId);

        return ResponseEntity.ok(
                "Special hours deleted successfully");
    }
}



