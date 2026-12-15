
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

    public VendorProfileSummaryRepository(
            JdbcTemplate jdbcTemplate,
            @Value("${vendorKyc.getLatest}") String getLatestKycSql,
            @Value("${vendorGst.getLatest}") String getLatestGstSql,
            @Value("${vendorBank.getLatest}") String getLatestBankSql) {

        this.jdbcTemplate = jdbcTemplate;
        this.getLatestKycSql = getLatestKycSql;
        this.getLatestGstSql = getLatestGstSql;
        this.getLatestBankSql = getLatestBankSql;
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
}
