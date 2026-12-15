
package app.repository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class VendorProfileRepository {

    private final JdbcTemplate jdbcTemplate;

    @Value("${vendor.profile.existsByEmail}")
    private String existsByEmailSql;

    @Value("${vendor.profile.update}")
    private String updateVendorSql;

    public VendorProfileRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    
    
    @Value("${vendor.profile.existsByVendorIdAndEmail}")
    private String existsByVendorIdAndEmailSql;

    // CHECK EMAIL ALREADY REGISTERED
    public boolean existsByEmail(String email) {

        Integer count = jdbcTemplate.queryForObject(
                existsByEmailSql,
                Integer.class,
                email
        );

        return count != null && count > 0;
    }

    // UPDATE EXISTING VENDOR PROFILE
    public int updateVendorProfile(String vendorId, String vendorName) {

        return jdbcTemplate.update(
                updateVendorSql,
                vendorName,
                vendorId
        );
    }
    
    
    public boolean existsByVendorIdAndEmail(String vendorId, String email) {

        Integer count = jdbcTemplate.queryForObject(
                existsByVendorIdAndEmailSql,
                Integer.class,
                vendorId,
                email
        );

        return count != null && count > 0;
    }
}
