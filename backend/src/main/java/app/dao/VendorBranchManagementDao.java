
package app.dao;

import java.time.LocalDate;
import java.util.List;

import app.dto.BranchResponse;
import app.dto.BranchStatusResponse;
import app.dto.BranchTimingResponse;
import app.dto.BranchSpecialHoursResponse;
import app.entity.Branch;
import app.entity.BranchTiming;
import app.entity.BranchSpecialHours;

public interface VendorBranchManagementDao {

    // Vendor validation
    boolean existsVendor(String vendorId);

    // Branch code validation
    boolean existsBranchCode(String vendorId, String branchCode);

    boolean existsBranchCodeForOtherBranch(
            String vendorId,
            String branchCode,
            String branchId);

    // Branch creation
    int saveBranch(Branch branch);

    // Branch retrieval
    BranchResponse getBranchById(
            String branchId,
            String vendorId);

    List<BranchResponse> getBranchesByVendor(String vendorId);

    // Branch editing
    int updateBranch(Branch branch);

    // Branch location management
    int updateBranchLocation(
            String branchId,
            String vendorId,
            Double latitude,
            Double longitude);

    // Weekly timing management
    int countTimingsByBranch(
            String branchId,
            String vendorId);

    int deleteTimingsByBranch(
            String branchId,
            String vendorId);

    int saveTiming(BranchTiming timing);

    List<BranchTimingResponse> getTimingsByBranch(
            String branchId,
            String vendorId);

    // Branch operational status management
    int updateOperationalStatus(
            String branchId,
            String vendorId,
            String operationalStatus,
            String reason);

    BranchStatusResponse getBranchStatus(
            String branchId,
            String vendorId);

    // Special hours management
    boolean existsSpecialHours(
            String branchId,
            String vendorId,
            LocalDate specialDate);

    boolean existsSpecialHoursForUpdate(
            String branchId,
            String vendorId,
            LocalDate specialDate,
            String specialHoursId);

    int saveSpecialHours(BranchSpecialHours specialHours);

    List<BranchSpecialHoursResponse> getSpecialHoursByBranch(
            String branchId,
            String vendorId);

    BranchSpecialHoursResponse getSpecialHoursById(
            String branchId,
            String vendorId,
            String specialHoursId);

    int updateSpecialHours(BranchSpecialHours specialHours);

    int deleteSpecialHours(
            String branchId,
            String vendorId,
            String specialHoursId);

    // Vendor-specific ID sequence
    int getNextSequence(String vendorId, String entityType);
}

