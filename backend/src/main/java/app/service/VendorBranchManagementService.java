package app.service;

import java.util.List;

import app.dto.BranchLocationRequest;
import app.dto.BranchRequest;
import app.dto.BranchResponse;
import app.dto.BranchStatusRequest;
import app.dto.BranchStatusResponse;
import app.dto.BranchTimingResponse;
import app.dto.BranchTimingsRequest;
import app.dto.BranchSpecialHoursRequest;
import app.dto.BranchSpecialHoursResponse;

public interface VendorBranchManagementService {

    // ==========================================
    // BRANCH MANAGEMENT
    // ==========================================

    // Create branch
    String createBranch(BranchRequest request);

    // Get branch by ID for a specific vendor
    BranchResponse getBranchById(
            String branchId,
            String vendorId);

    // Get all branches belonging to a vendor
    List<BranchResponse> getBranchesByVendor(String vendorId);

    // Update branch details
    String updateBranch(
            String branchId,
            String vendorId,
            BranchRequest request);

    // Update branch location
    String updateBranchLocation(
            String branchId,
            String vendorId,
            BranchLocationRequest request);


    // ==========================================
    // WEEKLY TIMING MANAGEMENT
    // ==========================================

    // Create initial weekly timings - POST
    void createBranchTimings(
            String branchId,
            String vendorId,
            BranchTimingsRequest request);

    // Update weekly timings - PUT
    void updateBranchTimings(
            String branchId,
            String vendorId,
            BranchTimingsRequest request);

    // Get weekly timings - GET
    List<BranchTimingResponse> getBranchTimings(
            String branchId,
            String vendorId);


    // ==========================================
    // BRANCH OPERATIONAL STATUS
    // ==========================================

    // Update operational status
    BranchStatusResponse updateBranchStatus(
            String branchId,
            String vendorId,
            BranchStatusRequest request);

    // Get operational status
    BranchStatusResponse getBranchStatus(
            String branchId,
            String vendorId);


    // ==========================================
    // SPECIAL HOURS MANAGEMENT
    // ==========================================

    // Create special hours - POST
    BranchSpecialHoursResponse createSpecialHours(
            String branchId,
            String vendorId,
            BranchSpecialHoursRequest request);

    // Get all special hours - GET
    List<BranchSpecialHoursResponse> getSpecialHours(
            String branchId,
            String vendorId);

    // Update special hours - PUT
    BranchSpecialHoursResponse updateSpecialHours(
            String branchId,
            String vendorId,
            String specialHoursId,
            BranchSpecialHoursRequest request);

    // Delete special hours - DELETE
    void deleteSpecialHours(
            String branchId,
            String vendorId,
            String specialHoursId);
}
