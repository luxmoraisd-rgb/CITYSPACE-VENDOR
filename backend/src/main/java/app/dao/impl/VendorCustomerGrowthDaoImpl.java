package app.dao.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.VendorCustomerGrowthDao;
import app.dto.response.CustomerGrowthResponse;
import app.mapper.CustomerSummaryRowMapper;
import app.mapper.CustomerMonthlyRowMapper;
import app.mapper.CustomerWeeklyRowMapper;
import app.mapper.CustomerDailyRowMapper;

@Repository
public class VendorCustomerGrowthDaoImpl implements VendorCustomerGrowthDao {

    // ==========================================
    // JDBC TEMPLATE
    // ==========================================

    @Autowired
    private JdbcTemplate jdbcTemplate;


    // ==========================================
    // ROW MAPPERS
    // ==========================================

    @Autowired
    private CustomerSummaryRowMapper customerSummaryRowMapper;

    @Autowired
    private CustomerMonthlyRowMapper customerMonthlyRowMapper;

    @Autowired
    private CustomerWeeklyRowMapper customerWeeklyRowMapper;

    @Autowired
    private CustomerDailyRowMapper customerDailyRowMapper;


    // ==========================================
    // SQL QUERIES
    // ==========================================

    @Value("${vendor.customer.summary}")
    private String customerSummaryQuery;

    @Value("${vendor.customer.monthly.trends}")
    private String customerMonthlyQuery;

    @Value("${vendor.customer.weekly.trends}")
    private String customerWeeklyQuery;

    @Value("${vendor.customer.daily.trends}")
    private String customerDailyQuery;


    // ==========================================
    // CUSTOMER SUMMARY
    // ==========================================

    @Override
    public CustomerGrowthResponse getCustomerSummary(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate) {

        return jdbcTemplate.queryForObject(
                customerSummaryQuery,
                customerSummaryRowMapper,
                startDate,
                startDate,
                endDate,
                startDate,
                startDate,
                endDate,
                vendorId
        );
    }


    // ==========================================
    // MONTHLY CUSTOMER GROWTH
    // ==========================================

    @Override
    public List<CustomerGrowthResponse> getMonthlyCustomerGrowth(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate) {

        return jdbcTemplate.query(
                customerMonthlyQuery,
                customerMonthlyRowMapper,
                vendorId,
                vendorId,
                startDate,
                endDate
        );
    }


    // ==========================================
    // WEEKLY CUSTOMER GROWTH
    // ==========================================

    @Override
    public List<CustomerGrowthResponse> getWeeklyCustomerGrowth(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate) {

        return jdbcTemplate.query(
                customerWeeklyQuery,
                customerWeeklyRowMapper,
                vendorId,
                vendorId,
                startDate,
                endDate
        );
    }


    // ==========================================
    // DAILY CUSTOMER GROWTH
    // ==========================================

    @Override
    public List<CustomerGrowthResponse> getDailyCustomerGrowth(
            String vendorId,
            LocalDate startDate,
            LocalDate endDate) {

        return jdbcTemplate.query(
                customerDailyQuery,
                customerDailyRowMapper,
                vendorId,
                vendorId,
                startDate,
                endDate
        );
    }

}