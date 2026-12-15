
package app.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class VendorKycDatabaseInitializer {

    private final JdbcTemplate jdbcTemplate;

    @Value("${vendorKyc.createTable}")
    private String createTableSql;

    public VendorKycDatabaseInitializer(
            JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void initialize() {

        jdbcTemplate.execute(createTableSql);

        System.out.println(
            "Vendor KYC table initialized successfully."
        );
    }
}
