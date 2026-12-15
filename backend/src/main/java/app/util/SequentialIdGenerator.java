package app.util;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class SequentialIdGenerator {

    private final JdbcTemplate jdbcTemplate;

    public SequentialIdGenerator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public synchronized String nextId(String prefix, String maxIdQuery) {
        Long currentMax = jdbcTemplate.queryForObject(maxIdQuery, Long.class);
        long next = (currentMax == null ? 0L : currentMax) + 1L;
        return prefix + "-" + next;
    }
}
