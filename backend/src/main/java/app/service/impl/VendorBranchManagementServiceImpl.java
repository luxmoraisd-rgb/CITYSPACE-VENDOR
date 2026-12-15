package app.service.impl;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import app.dao.VendorBranchManagementDao;
import app.dto.BranchLocationRequest;
import app.dto.BranchRequest;
import app.dto.BranchResponse;
import app.dto.BranchStatusRequest;
import app.dto.BranchStatusResponse;
import app.dto.BranchTimingRequest;
import app.dto.BranchTimingResponse;
import app.dto.BranchTimingsRequest;
import app.dto.BranchSpecialHoursRequest;
import app.dto.BranchSpecialHoursResponse;
import app.entity.Branch;
import app.entity.BranchTiming;
import app.entity.BranchSpecialHours;
import app.exception.BranchNotFoundException;
import app.exception.DuplicateBranchCodeException;
import app.exception.VendorNotFoundException;
import app.service.VendorBranchManagementService;

@Service
public class VendorBranchManagementServiceImpl
        implements VendorBranchManagementService {

    @Autowired
    private VendorBranchManagementDao vendorBranchManagementDao;


    // ==========================================
    // 1. CREATE BRANCH
    // ==========================================

    @Override
    @Transactional
    public String createBranch(BranchRequest request) {

        if (!vendorBranchManagementDao.existsVendor(
                request.getVendorId())) {

            throw new VendorNotFoundException(
                    "Vendor not found with ID: " + request.getVendorId());
        }

        if (vendorBranchManagementDao.existsBranchCode(
                request.getVendorId(),
                request.getBranchCode())) {

            throw new DuplicateBranchCodeException(
                    "Branch code already exists: " + request.getBranchCode());
        }

        String branchId = generateBranchId(request.getVendorId());

        Branch branch = new Branch();

        branch.setBranchId(branchId);
        branch.setVendorId(request.getVendorId());
        branch.setBranchName(request.getBranchName());
        branch.setBranchCode(request.getBranchCode());
        branch.setBranchManager(request.getBranchManager());
        branch.setPhoneNumber(request.getPhoneNumber());
        branch.setEmail(request.getEmail());
        branch.setBranchType(request.getBranchType());
        branch.setAddressLine1(request.getAddressLine1());
        branch.setAddressLine2(request.getAddressLine2());
        branch.setCity(request.getCity());
        branch.setState(request.getState());
        branch.setPincode(request.getPincode());

        branch.setStatus("PENDING");
        branch.setCreatedBy(request.getVendorId());

        int rowsAffected =
                vendorBranchManagementDao.saveBranch(branch);

        if (rowsAffected != 1) {
            throw new IllegalStateException(
                    "Unable to create branch");
        }

        return branchId;
    }


    // ==========================================
    // 2. GET BRANCH BY ID
    // ==========================================

    @Override
    public BranchResponse getBranchById(
            String branchId,
            String vendorId) {

        BranchResponse response =
                vendorBranchManagementDao.getBranchById(
                        branchId,
                        vendorId);

        if (response == null) {
            throw new BranchNotFoundException(
                    "Branch not found with ID: " + branchId);
        }

        return response;
    }


    // ==========================================
    // 3. GET ALL BRANCHES BY VENDOR
    // ==========================================

    @Override
    public List<BranchResponse> getBranchesByVendor(String vendorId) {

        if (!vendorBranchManagementDao.existsVendor(vendorId)) {
            throw new VendorNotFoundException(
                    "Vendor not found with ID: " + vendorId);
        }

        return vendorBranchManagementDao.getBranchesByVendor(vendorId);
    }


    // ==========================================
    // 4. UPDATE BRANCH DETAILS
    // ==========================================

    @Override
    @Transactional
    public String updateBranch(
            String branchId,
            String vendorId,
            BranchRequest request) {

        BranchResponse existingBranch =
                getBranchById(branchId, vendorId);

        verifyBranchOwnership(existingBranch, vendorId, branchId);

        boolean branchCodeExists =
                vendorBranchManagementDao.existsBranchCodeForOtherBranch(
                        vendorId,
                        request.getBranchCode(),
                        branchId);

        if (branchCodeExists) {
            throw new DuplicateBranchCodeException(
                    "Branch code already exists: " + request.getBranchCode());
        }

        Branch branch = new Branch();

        branch.setBranchId(branchId);
        branch.setVendorId(vendorId);
        branch.setBranchName(request.getBranchName());
        branch.setBranchCode(request.getBranchCode());
        branch.setBranchManager(request.getBranchManager());
        branch.setPhoneNumber(request.getPhoneNumber());
        branch.setEmail(request.getEmail());
        branch.setBranchType(request.getBranchType());
        branch.setAddressLine1(request.getAddressLine1());
        branch.setAddressLine2(request.getAddressLine2());
        branch.setCity(request.getCity());
        branch.setState(request.getState());
        branch.setPincode(request.getPincode());
        branch.setUpdatedBy(vendorId);

        int rowsAffected =
                vendorBranchManagementDao.updateBranch(branch);

        if (rowsAffected != 1) {
            throw new IllegalStateException(
                    "Unable to update branch details");
        }

        return "Branch Updated Successfully";
    }


    // ==========================================
    // 5. UPDATE BRANCH LOCATION
    // ==========================================

    @Override
    @Transactional
    public String updateBranchLocation(
            String branchId,
            String vendorId,
            BranchLocationRequest request) {

        BranchResponse existingBranch =
                getBranchById(branchId, vendorId);

        verifyBranchOwnership(existingBranch, vendorId, branchId);

        int rowsAffected =
                vendorBranchManagementDao.updateBranchLocation(
                        branchId,
                        vendorId,
                        request.getLatitude(),
                        request.getLongitude());

        if (rowsAffected != 1) {
            throw new IllegalStateException(
                    "Unable to update branch location");
        }

        return "Branch Location Updated Successfully";
    }


    // ==========================================
    // 6. CREATE INITIAL WEEKLY TIMINGS - POST
    // ==========================================

    @Override
    @Transactional
    public void createBranchTimings(
            String branchId,
            String vendorId,
            BranchTimingsRequest request) {

        BranchResponse existingBranch =
                getBranchById(branchId, vendorId);

        verifyBranchOwnership(existingBranch, vendorId, branchId);

        int existingCount =
                vendorBranchManagementDao.countTimingsByBranch(
                        branchId,
                        vendorId);

        if (existingCount > 0) {
            throw new IllegalStateException(
                    "Weekly timings already exist for this branch. "
                    + "Use PUT API to update timings.");
        }

        validateAndSaveTimings(branchId, vendorId, request);
    }


    // ==========================================
    // 7. UPDATE WEEKLY TIMINGS - PUT
    // ==========================================

    @Override
    @Transactional
    public void updateBranchTimings(
            String branchId,
            String vendorId,
            BranchTimingsRequest request) {

        BranchResponse existingBranch =
                getBranchById(branchId, vendorId);

        verifyBranchOwnership(existingBranch, vendorId, branchId);

        validateWeeklyTimings(request);

        vendorBranchManagementDao.deleteTimingsByBranch(
                branchId,
                vendorId);

        saveWeeklyTimings(branchId, vendorId, request);
    }


    // ==========================================
    // 8. GET WEEKLY TIMINGS - GET
    // ==========================================

    @Override
    public List<BranchTimingResponse> getBranchTimings(
            String branchId,
            String vendorId) {

        BranchResponse existingBranch =
                getBranchById(branchId, vendorId);

        verifyBranchOwnership(existingBranch, vendorId, branchId);

        return vendorBranchManagementDao.getTimingsByBranch(
                branchId,
                vendorId);
    }


    // ==========================================
    // 9. WEEKLY TIMING VALIDATION
    // ==========================================

    private void validateAndSaveTimings(
            String branchId,
            String vendorId,
            BranchTimingsRequest request) {

        validateWeeklyTimings(request);

        saveWeeklyTimings(branchId, vendorId, request);
    }


    private void validateWeeklyTimings(
            BranchTimingsRequest request) {

        if (request == null ||
                request.getTimings() == null ||
                request.getTimings().size() != 7) {

            throw new IllegalArgumentException(
                    "Please provide timings for all seven days");
        }

        Set<DayOfWeek> selectedDays = new HashSet<>();

        for (BranchTimingRequest timing : request.getTimings()) {

            if (timing == null ||
                    timing.getDayOfWeek() == null ||
                    timing.getDayOfWeek().isBlank()) {

                throw new IllegalArgumentException(
                        "Day of week is required");
            }

            DayOfWeek day;

            try {
                day = DayOfWeek.valueOf(
                        timing.getDayOfWeek()
                                .trim()
                                .toUpperCase(Locale.ROOT));

            } catch (IllegalArgumentException ex) {

                throw new IllegalArgumentException(
                        "Invalid day: " + timing.getDayOfWeek());
            }

            if (!selectedDays.add(day)) {
                throw new IllegalArgumentException(
                        "Duplicate timing entry for: " + day);
            }

            if (timing.getIsClosed() == null) {
                throw new IllegalArgumentException(
                        "Closed status is required for " + day);
            }

            if (!timing.getIsClosed()) {

                if (timing.getOpeningTime() == null ||
                        timing.getClosingTime() == null) {

                    throw new IllegalArgumentException(
                            "Opening and closing times are required for " + day);
                }

                if (!timing.getClosingTime()
                        .isAfter(timing.getOpeningTime())) {

                    throw new IllegalArgumentException(
                            "Closing time must be after opening time for " + day);
                }

            } else {

                if (timing.getOpeningTime() != null ||
                        timing.getClosingTime() != null) {

                    throw new IllegalArgumentException(
                            "Closed days must not contain opening or closing times");
                }
            }
        }

        if (selectedDays.size() != 7) {
            throw new IllegalArgumentException(
                    "All seven unique days must be provided");
        }
    }


    // ==========================================
    // 10. SAVE WEEKLY TIMINGS
    // ==========================================

    private void saveWeeklyTimings(
            String branchId,
            String vendorId,
            BranchTimingsRequest request) {

        for (BranchTimingRequest timingRequest : request.getTimings()) {

            BranchTiming timing = new BranchTiming();

            timing.setTimingId(generateTimingId(vendorId));
            timing.setBranchId(branchId);
            timing.setVendorId(vendorId);

            timing.setDayOfWeek(
                    timingRequest.getDayOfWeek()
                            .trim()
                            .toUpperCase(Locale.ROOT));

            timing.setOpeningTime(timingRequest.getOpeningTime());
            timing.setClosingTime(timingRequest.getClosingTime());
            timing.setIsClosed(timingRequest.getIsClosed());
            timing.setCreatedBy(vendorId);

            int rowsAffected =
                    vendorBranchManagementDao.saveTiming(timing);

            if (rowsAffected != 1) {
                throw new IllegalStateException(
                        "Unable to save branch timing for "
                                + timing.getDayOfWeek());
            }
        }
    }


    // ==========================================
    // 11. UPDATE BRANCH OPERATIONAL STATUS
    // ==========================================

    @Override
    @Transactional
    public BranchStatusResponse updateBranchStatus(
            String branchId,
            String vendorId,
            BranchStatusRequest request) {

        BranchResponse branch =
                getBranchById(branchId, vendorId);

        verifyBranchOwnership(branch, vendorId, branchId);

        if (!"APPROVED".equals(branch.getStatus())) {
            throw new IllegalStateException(
                    "Only admin-approved branches can change operational status");
        }

        int rowsAffected =
                vendorBranchManagementDao.updateOperationalStatus(
                        branchId,
                        vendorId,
                        request.getOperationalStatus(),
                        request.getReason());

        if (rowsAffected != 1) {
            throw new IllegalStateException(
                    "Unable to update branch operational status");
        }

        return vendorBranchManagementDao.getBranchStatus(
                branchId,
                vendorId);
    }


    // ==========================================
    // 12. GET BRANCH OPERATIONAL STATUS
    // ==========================================

    @Override
    public BranchStatusResponse getBranchStatus(
            String branchId,
            String vendorId) {

        BranchResponse branch =
                getBranchById(branchId, vendorId);

        verifyBranchOwnership(branch, vendorId, branchId);

        return vendorBranchManagementDao.getBranchStatus(
                branchId,
                vendorId);
    }


    // ==========================================
    // 13. CREATE SPECIAL HOURS - POST
    // ==========================================

    @Override
    @Transactional
    public BranchSpecialHoursResponse createSpecialHours(
            String branchId,
            String vendorId,
            BranchSpecialHoursRequest request) {

        BranchResponse branch =
                getBranchById(branchId, vendorId);

        verifyBranchOwnership(branch, vendorId, branchId);

        validateSpecialHours(request);

        if (request.getSpecialDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Special date cannot be in the past");
        }

        boolean alreadyExists =
                vendorBranchManagementDao.existsSpecialHours(
                        branchId,
                        vendorId,
                        request.getSpecialDate());

        if (alreadyExists) {
            throw new IllegalArgumentException(
                    "Special hours already exist for this date");
        }

        BranchSpecialHours specialHours = new BranchSpecialHours();

        String specialHoursId = generateSpecialHoursId(vendorId);

        specialHours.setSpecialHoursId(specialHoursId);
        specialHours.setBranchId(branchId);
        specialHours.setVendorId(vendorId);
        specialHours.setSpecialDate(request.getSpecialDate());
        specialHours.setOpeningTime(request.getOpeningTime());
        specialHours.setClosingTime(request.getClosingTime());
        specialHours.setIsClosed(request.getIsClosed());
        specialHours.setReason(request.getReason());
        specialHours.setCreatedBy(vendorId);

        int rowsAffected =
                vendorBranchManagementDao.saveSpecialHours(specialHours);

        if (rowsAffected != 1) {
            throw new IllegalStateException(
                    "Unable to create special hours");
        }

        return vendorBranchManagementDao.getSpecialHoursById(
                branchId,
                vendorId,
                specialHoursId);
    }


    // ==========================================
    // 14. GET ALL SPECIAL HOURS - GET
    // ==========================================

    @Override
    public List<BranchSpecialHoursResponse> getSpecialHours(
            String branchId,
            String vendorId) {

        BranchResponse branch =
                getBranchById(branchId, vendorId);

        verifyBranchOwnership(branch, vendorId, branchId);

        return vendorBranchManagementDao.getSpecialHoursByBranch(
                branchId,
                vendorId);
    }


    // ==========================================
    // 15. UPDATE SPECIAL HOURS - PUT
    // ==========================================

    @Override
    @Transactional
    public BranchSpecialHoursResponse updateSpecialHours(
            String branchId,
            String vendorId,
            String specialHoursId,
            BranchSpecialHoursRequest request) {

        BranchResponse branch =
                getBranchById(branchId, vendorId);

        verifyBranchOwnership(branch, vendorId, branchId);

        BranchSpecialHoursResponse existing =
                vendorBranchManagementDao.getSpecialHoursById(
                        branchId,
                        vendorId,
                        specialHoursId);

        if (existing == null) {
            throw new IllegalArgumentException(
                    "Special hours not found with ID: " + specialHoursId);
        }

        validateSpecialHours(request);

        boolean duplicateDate =
                vendorBranchManagementDao.existsSpecialHoursForUpdate(
                        branchId,
                        vendorId,
                        request.getSpecialDate(),
                        specialHoursId);

        if (duplicateDate) {
            throw new IllegalArgumentException(
                    "Another special-hours record already exists for this date");
        }

        BranchSpecialHours specialHours = new BranchSpecialHours();

        specialHours.setSpecialHoursId(specialHoursId);
        specialHours.setBranchId(branchId);
        specialHours.setVendorId(vendorId);
        specialHours.setSpecialDate(request.getSpecialDate());
        specialHours.setOpeningTime(request.getOpeningTime());
        specialHours.setClosingTime(request.getClosingTime());
        specialHours.setIsClosed(request.getIsClosed());
        specialHours.setReason(request.getReason());
        specialHours.setUpdatedBy(vendorId);

        int rowsAffected =
                vendorBranchManagementDao.updateSpecialHours(specialHours);

        if (rowsAffected != 1) {
            throw new IllegalStateException(
                    "Unable to update special hours");
        }

        return vendorBranchManagementDao.getSpecialHoursById(
                branchId,
                vendorId,
                specialHoursId);
    }


    // ==========================================
    // 16. DELETE SPECIAL HOURS - DELETE
    // ==========================================

    @Override
    @Transactional
    public void deleteSpecialHours(
            String branchId,
            String vendorId,
            String specialHoursId) {

        BranchResponse branch =
                getBranchById(branchId, vendorId);

        verifyBranchOwnership(branch, vendorId, branchId);

        BranchSpecialHoursResponse existing =
                vendorBranchManagementDao.getSpecialHoursById(
                        branchId,
                        vendorId,
                        specialHoursId);

        if (existing == null) {
            throw new IllegalArgumentException(
                    "Special hours not found with ID: " + specialHoursId);
        }

        int rowsAffected =
                vendorBranchManagementDao.deleteSpecialHours(
                        branchId,
                        vendorId,
                        specialHoursId);

        if (rowsAffected != 1) {
            throw new IllegalStateException(
                    "Unable to delete special hours");
        }
    }


    // ==========================================
    // 17. SPECIAL HOURS VALIDATION
    // ==========================================

    private void validateSpecialHours(
            BranchSpecialHoursRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Special hours request is required");
        }

        if (request.getSpecialDate() == null) {
            throw new IllegalArgumentException(
                    "Special date is required");
        }

        if (request.getIsClosed() == null) {
            throw new IllegalArgumentException(
                    "Closed status is required");
        }

        if (request.getIsClosed()) {

            if (request.getOpeningTime() != null ||
                    request.getClosingTime() != null) {

                throw new IllegalArgumentException(
                        "Closed dates must not contain opening or closing times");
            }

        } else {

            if (request.getOpeningTime() == null ||
                    request.getClosingTime() == null) {

                throw new IllegalArgumentException(
                        "Opening and closing times are required");
            }

            if (!request.getClosingTime()
                    .isAfter(request.getOpeningTime())) {

                throw new IllegalArgumentException(
                        "Closing time must be after opening time");
            }
        }
    }


    // ==========================================
    // 18. BRANCH OWNERSHIP VALIDATION
    // ==========================================

    private void verifyBranchOwnership(
            BranchResponse branch,
            String vendorId,
            String branchId) {

        if (branch == null ||
                !vendorId.equals(branch.getVendorId())) {

            throw new BranchNotFoundException(
                    "Branch not found with ID: " + branchId);
        }
    }


    // ==========================================
    // 19. ID GENERATION
    // ==========================================

    private String generateBranchId(String vendorId) {

        int sequence =
                vendorBranchManagementDao.getNextSequence(
                        vendorId, "BRANCH");

        return "CSBRN" + String.format("%03d", sequence);
    }

    private String generateTimingId(String vendorId) {

        int sequence =
                vendorBranchManagementDao.getNextSequence(
                        vendorId, "TIMING");

        return "CSBTM" + String.format("%03d", sequence);
    }

    private String generateSpecialHoursId(String vendorId) {

        int sequence =
                vendorBranchManagementDao.getNextSequence(
                        vendorId, "SPECIAL_HOURS");

        return "CSSPH" + String.format("%03d", sequence);
    }
}


