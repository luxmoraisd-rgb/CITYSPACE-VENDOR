package app.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class VendorBankDatabaseInitializer {

    private final JdbcTemplate jdbcTemplate;

    @Value("${vendorBank.createTable}")
    private String createTableSql;

    public VendorBankDatabaseInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void initialize() {
        jdbcTemplate.execute(createTableSql);
        Integer vendorIdColumnCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = 'vendor_id'",
                Integer.class,
                "vendor_bank_details");
        if (vendorIdColumnCount != null && vendorIdColumnCount == 0) {
            jdbcTemplate.execute("ALTER TABLE vendor_bank_details ADD COLUMN vendor_id VARCHAR(36) NULL");
        }
        System.out.println("Vendor Bank table initialized successfully.");
    }
}