package app.dao.impl;

import java.sql.Timestamp;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.VendorAuthLoginHistoryDao;
import app.entity.VendorAuthLoginHistory;
import app.mapper.VendorAuthLoginHistoryRowMapper;

@Repository
public class VendorAuthLoginHistoryDaoImpl implements VendorAuthLoginHistoryDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private VendorAuthLoginHistoryRowMapper loginHistoryRowMapper;


    // ==========================================
    // INSERT QUERY
    // ==========================================

    @Value("${vendor.loginHistory.insert}")
    private String insertLoginHistoryQuery;


    // ==========================================
    // SELECT QUERIES
    // ==========================================

    @Value("${vendor.loginHistory.find.by.id}")
    private String findByHistoryIdQuery;

    @Value("${vendor.loginHistory.find.by.vendorId}")
    private String findByVendorIdQuery;

    @Value("${vendor.loginHistory.find.latest.by.vendorId}")
    private String findLatestByVendorIdQuery;


    // ==========================================
    // INSERT LOGIN HISTORY
    // ==========================================

    @Override
    public int saveLoginHistory(VendorAuthLoginHistory loginHistory) {

        return jdbcTemplate.update(
                insertLoginHistoryQuery,
                loginHistory.getVendorAuth().getVendorId(),
                loginHistory.getLoginStatus().name(),
                loginHistory.getFailureReason(),
                loginHistory.getDeviceInfo(),
                loginHistory.getIpAddress()
        );
    }


    // ==========================================
    // FIND LOGIN HISTORY BY ID
    // ==========================================

    @Override
    public List<VendorAuthLoginHistory> findByHistoryId(Long historyId) {

        return jdbcTemplate.query(
                findByHistoryIdQuery,
                loginHistoryRowMapper,
                historyId
        );
    }


    // ==========================================
    // FIND LOGIN HISTORY BY VENDOR ID
    // ==========================================

    @Override
    public List<VendorAuthLoginHistory> findByVendorId(String vendorId) {

        return jdbcTemplate.query(
                findByVendorIdQuery,
                loginHistoryRowMapper,
                vendorId
        );
    }


    // ==========================================
    // FIND LATEST LOGIN HISTORY
    // ==========================================

    @Override
    public List<VendorAuthLoginHistory> findLatestByVendorId(String vendorId) {

        return jdbcTemplate.query(
                findLatestByVendorIdQuery,
                loginHistoryRowMapper,
                vendorId
        );
    }

}