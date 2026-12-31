package app.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class StoreRegistrationDatabaseInitializer {

    private final JdbcTemplate jdbcTemplate;

    @Value("${store.registration.createTable}")
    private String createTableSql;

    public StoreRegistrationDatabaseInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void initialize() {
        jdbcTemplate.execute(createTableSql);
        ensureColumn("subcategories", "LONGTEXT NULL");
        ensureColumn("working_days_hours", "LONGTEXT NULL");
        System.out.println("Vendor store details table initialized successfully.");
    }

    private void ensureColumn(String columnName, String columnDefinition) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS "
                        + "WHERE TABLE_SCHEMA = DATABASE() "
                        + "AND TABLE_NAME = 'vendor_store_details' "
                        + "AND COLUMN_NAME = ?",
                Integer.class,
                columnName);

        if (count != null && count == 0) {
            jdbcTemplate.execute(
                    "ALTER TABLE vendor_store_details ADD COLUMN "
                            + columnName
                            + " "
                            + columnDefinition);
        }
    }
}
