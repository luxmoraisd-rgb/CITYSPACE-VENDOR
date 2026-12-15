
package app.repository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class VendorGstRepository {

    private final JdbcTemplate jdbcTemplate;

    @Value("${vendorGst.save}")
    private String saveGstSql;

    public VendorGstRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int saveGst(
            String vendorId,
            String gstNumber,
            String legalName,
            String businessType,
            String registrationNumber,
            String businessAddress,
            String gstCertificatePath) {

        return jdbcTemplate.update(
                saveGstSql,
                vendorId,
                gstNumber,
                legalName,
                businessType,
                registrationNumber,
                businessAddress,
                gstCertificatePath
        );
    }
}
