
package app.dao.impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.VendorBranchManagementDao;
import app.dto.BranchResponse;
import app.dto.BranchStatusResponse;
import app.dto.BranchTimingResponse;
import app.dto.BranchSpecialHoursResponse;
import app.entity.Branch;
import app.entity.BranchTiming;
import app.entity.BranchSpecialHours;
import app.mapper.BranchRowMapper;
import app.mapper.BranchStatusRowMapper;
import app.mapper.BranchTimingRowMapper;
import app.mapper.BranchSpecialHoursRowMapper;

@Repository
public class VendorBranchManagementDaoImpl
        implements VendorBranchManagementDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private BranchRowMapper branchRowMapper;

    @Autowired
    private BranchTimingRowMapper branchTimingRowMapper;

    @Autowired
    private BranchStatusRowMapper branchStatusRowMapper;

    @Autowired
    private BranchSpecialHoursRowMapper branchSpecialHoursRowMapper;

    // ==========================================
    // SQL PROPERTY INJECTIONS
    // ==========================================

    @Value("${branch.checkVendor}")
    private String checkVendorQuery;

    @Value("${branch.checkBranchCode}")
    private String checkBranchCodeQuery;

    @Value("${branch.insert}")
    private String insertBranchQuery;

    @Value("${branch.getById}")
    private String getBranchByIdQuery;

    @Value("${branch.getByVendor}")
    private String getBranchesByVendorQuery;

    @Value("${branch.checkDuplicateCodeForEdit}")
    private String checkDuplicateCodeForEditQuery;

    @Value("${branch.update}")
    private String updateBranchQuery;

    @Value("${branch.updateLocation}")
    private String updateBranchLocationQuery;

    @Value("${branchTiming.countByBranch}")
    private String countTimingsQuery;

    @Value("${branchTiming.delete}")
    private String deleteTimingsQuery;

    @Value("${branchTiming.insert}")
    private String insertTimingQuery;

    @Value("${branchTiming.getByBranch}")
    private String getTimingsByBranchQuery;

    @Value("${branch.updateOperationalStatus}")
    private String updateOperationalStatusQuery;

    @Value("${branch.getStatus}")
    private String getBranchStatusQuery;

    @Value("${branchSpecialHours.checkDuplicate}")
    private String checkSpecialHoursDuplicateQuery;

    @Value("${branchSpecialHours.checkDuplicateForUpdate}")
    private String checkSpecialHoursDuplicateForUpdateQuery;

    @Value("${branchSpecialHours.insert}")
    private String insertSpecialHoursQuery;

    @Value("${branchSpecialHours.getByBranch}")
    private String getSpecialHoursByBranchQuery;

    @Value("${branchSpecialHours.getById}")
    private String getSpecialHoursByIdQuery;

    @Value("${branchSpecialHours.update}")
    private String updateSpecialHoursQuery;

    @Value("${branchSpecialHours.delete}")
    private String deleteSpecialHoursQuery;

    @Value("${vendorIdSequence.next}")
    private String nextSequenceSql;

    @Value("${vendorIdSequence.getLast}")
    private String getLastSequenceSql;


    // ==========================================
    // VENDOR VALIDATION
    // ==========================================

    @Override
    public boolean existsVendor(String vendorId) {

        Integer count = jdbcTemplate.queryForObject(
                checkVendorQuery,
                Integer.class,
                vendorId
        );

        return count != null && count > 0;
    }


    // ==========================================
    // BRANCH CODE VALIDATION
    // ==========================================

    @Override
    public boolean existsBranchCode(
            String vendorId,
            String branchCode) {

        Integer count = jdbcTemplate.queryForObject(
                checkBranchCodeQuery,
                Integer.class,
                vendorId,
                branchCode
        );

        return count != null && count > 0;
    }

    @Override
    public boolean existsBranchCodeForOtherBranch(
            String vendorId,
            String branchCode,
            String branchId) {

        Integer count = jdbcTemplate.queryForObject(
                checkDuplicateCodeForEditQuery,
                Integer.class,
                vendorId,
                branchCode,
                branchId
        );

        return count != null && count > 0;
    }


    // ==========================================
    // BRANCH CREATION
    // ==========================================

    @Override
    public int saveBranch(Branch branch) {

        return jdbcTemplate.update(
                insertBranchQuery,
                branch.getBranchId(),
                branch.getVendorId(),
                branch.getBranchName(),
                branch.getBranchCode(),
                branch.getBranchManager(),
                branch.getPhoneNumber(),
                branch.getEmail(),
                branch.getBranchType(),
                branch.getAddressLine1(),
                branch.getAddressLine2(),
                branch.getCity(),
                branch.getState(),
                branch.getPincode(),
                branch.getStatus(),
                LocalDateTime.now(),
                branch.getCreatedBy()
        );
    }


    // ==========================================
    // BRANCH RETRIEVAL
    // ==========================================

    @Override
    public BranchResponse getBranchById(
            String branchId,
            String vendorId) {

        List<BranchResponse> branches = jdbcTemplate.query(
                getBranchByIdQuery,
                branchRowMapper,
                branchId,
                vendorId
        );

        return branches.isEmpty() ? null : branches.get(0);
    }

    @Override
    public List<BranchResponse> getBranchesByVendor(
            String vendorId) {

        return jdbcTemplate.query(
                getBranchesByVendorQuery,
                branchRowMapper,
                vendorId
        );
    }


    // ==========================================
    // BRANCH EDITING
    // ==========================================

    @Override
    public int updateBranch(Branch branch) {

        return jdbcTemplate.update(
                updateBranchQuery,
                branch.getBranchName(),
                branch.getBranchCode(),
                branch.getBranchManager(),
                branch.getPhoneNumber(),
                branch.getEmail(),
                branch.getBranchType(),
                branch.getAddressLine1(),
                branch.getAddressLine2(),
                branch.getCity(),
                branch.getState(),
                branch.getPincode(),
                LocalDateTime.now(),
                branch.getUpdatedBy(),
                branch.getBranchId(),
                branch.getVendorId()
        );
    }


    // ==========================================
    // BRANCH LOCATION MANAGEMENT
    // ==========================================

    @Override
    public int updateBranchLocation(
            String branchId,
            String vendorId,
            Double latitude,
            Double longitude) {

        return jdbcTemplate.update(
                updateBranchLocationQuery,
                latitude,
                longitude,
                LocalDateTime.now(),
                vendorId,
                branchId,
                vendorId
        );
    }


    // ==========================================
    // WEEKLY TIMING MANAGEMENT
    // ==========================================

    @Override
    public int countTimingsByBranch(
            String branchId,
            String vendorId) {

        Integer count = jdbcTemplate.queryForObject(
                countTimingsQuery,
                Integer.class,
                branchId,
                vendorId
        );

        return count != null ? count : 0;
    }

    @Override
    public int deleteTimingsByBranch(
            String branchId,
            String vendorId) {

        return jdbcTemplate.update(
                deleteTimingsQuery,
                branchId,
                vendorId
        );
    }

    @Override
    public int saveTiming(BranchTiming timing) {

        return jdbcTemplate.update(
                insertTimingQuery,
                timing.getTimingId(),
                timing.getBranchId(),
                timing.getVendorId(),
                timing.getDayOfWeek(),
                timing.getOpeningTime(),
                timing.getClosingTime(),
                timing.getIsClosed(),
                timing.getCreatedBy(),
                LocalDateTime.now()
        );
    }

    @Override
    public List<BranchTimingResponse> getTimingsByBranch(
            String branchId,
            String vendorId) {

        return jdbcTemplate.query(
                getTimingsByBranchQuery,
                branchTimingRowMapper,
                branchId,
                vendorId
        );
    }


    // ==========================================
    // BRANCH OPERATIONAL STATUS
    // ==========================================

    @Override
    public int updateOperationalStatus(
            String branchId,
            String vendorId,
            String operationalStatus,
            String reason) {

        return jdbcTemplate.update(
                updateOperationalStatusQuery,
                operationalStatus,
                reason,
                LocalDateTime.now(),
                vendorId,
                branchId,
                vendorId,
                "APPROVED"
        );
    }

    @Override
    public BranchStatusResponse getBranchStatus(
            String branchId,
            String vendorId) {

        List<BranchStatusResponse> statuses = jdbcTemplate.query(
                getBranchStatusQuery,
                branchStatusRowMapper,
                branchId,
                vendorId
        );

        return statuses.isEmpty() ? null : statuses.get(0);
    }


    // ==========================================
    // SPECIAL HOURS MANAGEMENT
    // ==========================================

    @Override
    public boolean existsSpecialHours(
            String branchId,
            String vendorId,
            LocalDate specialDate) {

        Integer count = jdbcTemplate.queryForObject(
                checkSpecialHoursDuplicateQuery,
                Integer.class,
                branchId,
                vendorId,
                specialDate
        );

        return count != null && count > 0;
    }

    @Override
    public boolean existsSpecialHoursForUpdate(
            String branchId,
            String vendorId,
            LocalDate specialDate,
            String specialHoursId) {

        Integer count = jdbcTemplate.queryForObject(
                checkSpecialHoursDuplicateForUpdateQuery,
                Integer.class,
                branchId,
                vendorId,
                specialDate,
                specialHoursId
        );

        return count != null && count > 0;
    }

    @Override
    public int saveSpecialHours(
            BranchSpecialHours specialHours) {

        return jdbcTemplate.update(
                insertSpecialHoursQuery,
                specialHours.getSpecialHoursId(),
                specialHours.getBranchId(),
                specialHours.getVendorId(),
                specialHours.getSpecialDate(),
                specialHours.getOpeningTime(),
                specialHours.getClosingTime(),
                specialHours.getIsClosed(),
                specialHours.getReason(),
                LocalDateTime.now(),
                specialHours.getCreatedBy()
        );
    }

    @Override
    public List<BranchSpecialHoursResponse> getSpecialHoursByBranch(
            String branchId,
            String vendorId) {

        return jdbcTemplate.query(
                getSpecialHoursByBranchQuery,
                branchSpecialHoursRowMapper,
                branchId,
                vendorId
        );
    }

    @Override
    public BranchSpecialHoursResponse getSpecialHoursById(
            String branchId,
            String vendorId,
            String specialHoursId) {

        List<BranchSpecialHoursResponse> specialHours =
                jdbcTemplate.query(
                        getSpecialHoursByIdQuery,
                        branchSpecialHoursRowMapper,
                        specialHoursId,
                        branchId,
                        vendorId
                );

        return specialHours.isEmpty() ? null : specialHours.get(0);
    }

    @Override
    public int updateSpecialHours(
            BranchSpecialHours specialHours) {

        return jdbcTemplate.update(
                updateSpecialHoursQuery,
                specialHours.getSpecialDate(),
                specialHours.getOpeningTime(),
                specialHours.getClosingTime(),
                specialHours.getIsClosed(),
                specialHours.getReason(),
                LocalDateTime.now(),
                specialHours.getUpdatedBy(),
                specialHours.getSpecialHoursId(),
                specialHours.getBranchId(),
                specialHours.getVendorId()
        );
    }

    @Override
    public int deleteSpecialHours(
            String branchId,
            String vendorId,
            String specialHoursId) {

        return jdbcTemplate.update(
                deleteSpecialHoursQuery,
                specialHoursId,
                branchId,
                vendorId
        );
    }


    // ==========================================
    // VENDOR-SPECIFIC ID SEQUENCE
    // ==========================================

    @Override
    @Transactional
    public int getNextSequence(
            String vendorId,
            String entityType) {

        jdbcTemplate.update(
                nextSequenceSql,
                vendorId,
                entityType
        );

        return jdbcTemplate.queryForObject(
                getLastSequenceSql,
                Integer.class
        );
    }

}


