package app.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class StoreHoursDatabaseInitializer {

    private final JdbcTemplate jdbcTemplate;

    @Value("${store.hours.createTable}")
    private String createTableSql;

    public StoreHoursDatabaseInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostConstruct
    public void initialize() {
        jdbcTemplate.execute(createTableSql);
        System.out.println("Store hours table initialized successfully.");
    }
}
