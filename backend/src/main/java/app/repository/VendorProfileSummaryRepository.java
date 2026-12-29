package app.repository;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class VendorProfileSummaryRepository {

    private final JdbcTemplate jdbcTemplate;

    private final String getLatestKycSql;
    private final String getLatestGstSql;
    private final String getLatestBankSql;

    private final String checkKycSql;
    private final String checkGstSql;
    private final String checkBankSql;

    public VendorProfileSummaryRepository(
            JdbcTemplate jdbcTemplate,
            @Value("${vendorKyc.getLatest}") String getLatestKycSql,
            @Value("${vendorGst.getLatest}") String getLatestGstSql,
            @Value("${vendorBank.getLatest}") String getLatestBankSql,
            @Value("${vendorOnboarding.checkKyc}") String checkKycSql,
            @Value("${vendorOnboarding.checkGst}") String checkGstSql,
            @Value("${vendorOnboarding.checkBank}") String checkBankSql) {

        this.jdbcTemplate = jdbcTemplate;

        this.getLatestKycSql = getLatestKycSql;
        this.getLatestGstSql = getLatestGstSql;
        this.getLatestBankSql = getLatestBankSql;

        this.checkKycSql = checkKycSql;
        this.checkGstSql = checkGstSql;
        this.checkBankSql = checkBankSql;
    }

    public List<Map<String, Object>> getLatestKyc(String vendorId) {
        return jdbcTemplate.queryForList(getLatestKycSql, vendorId);
    }

    public List<Map<String, Object>> getLatestGst(String vendorId) {
        return jdbcTemplate.queryForList(getLatestGstSql, vendorId);
    }

    public List<Map<String, Object>> getLatestBank(String vendorId) {
        return jdbcTemplate.queryForList(getLatestBankSql, vendorId);
    }

    public boolean isKycCompleted(String vendorId) {
        return jdbcTemplate.queryForObject(
                checkKycSql, Integer.class, vendorId) > 0;
    }

    public boolean isGstCompleted(String vendorId) {
        return jdbcTemplate.queryForObject(
                checkGstSql, Integer.class, vendorId) > 0;
    }

    public boolean isBankCompleted(String vendorId) {
        return jdbcTemplate.queryForObject(
                checkBankSql, Integer.class, vendorId) > 0;
    }
}