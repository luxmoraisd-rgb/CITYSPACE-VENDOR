package app.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class StorePhotoDatabaseInitializer {

    private final JdbcTemplate jdbcTemplate;

    @Value("${store.photo.createTable}")
    private String createTableSql;

    public StorePhotoDatabaseInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void initialize() {
        jdbcTemplate.execute(createTableSql);

        ensureColumn("created_at", "TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP");
        ensureColumn("original_filename", "VARCHAR(255) NULL");
        ensureColumn("public_id", "VARCHAR(255) NULL");
        ensureColumn("file_format", "VARCHAR(50) NULL");
        ensureColumn("file_size_bytes", "BIGINT NULL");
        ensureColumn("image_width", "INT NULL");
        ensureColumn("image_height", "INT NULL");

        System.out.println("Store photos table initialized successfully.");
    }

    private void ensureColumn(String columnName, String columnDefinition) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS "
                        + "WHERE TABLE_SCHEMA = DATABASE() "
                        + "AND TABLE_NAME = 'store_photos' "
                        + "AND COLUMN_NAME = ?",
                Integer.class,
                columnName);

        if (count != null && count == 0) {
            jdbcTemplate.execute(
                    "ALTER TABLE store_photos ADD COLUMN "
                            + columnName
                            + " "
                            + columnDefinition);
        }
    }
}
