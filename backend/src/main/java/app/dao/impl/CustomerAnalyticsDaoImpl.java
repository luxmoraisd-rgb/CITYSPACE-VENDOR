
package app.dao.impl;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.CustomerAnalyticsDao;
import app.dto.CustomerMonthlyCount;
import app.mapper.CustomerMonthlyCountRowMapper;

@Repository
public class CustomerAnalyticsDaoImpl implements CustomerAnalyticsDao {

    private final JdbcTemplate jdbcTemplate;

    @Value("${customer.analytics.total}")
    private String totalQuery;

    @Value("${customer.analytics.new}")
    private String newQuery;

    @Value("${customer.analytics.repeat}")
    private String repeatQuery;

    @Value("${customer.analytics.retained}")
    private String retainedQuery;

    @Value("${customer.analytics.monthly.totals}")
    private String monthlyTotalsQuery;

    @Value("${customer.analytics.weekly.totals}")
    private String weeklyTotalsQuery;

    public CustomerAnalyticsDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private Timestamp toTimestamp(LocalDate date) {
        return Timestamp.valueOf(date.atStartOfDay());
    }

    @Override
    public Long getTotalCustomers(
            String vendorId, LocalDate start, LocalDate end) {

        return jdbcTemplate.queryForObject(
                totalQuery,
                Long.class,
                vendorId,
                toTimestamp(start),
                toTimestamp(end));
    }

    @Override
    public Long getNewCustomers(
            String vendorId, LocalDate start, LocalDate end) {

        return jdbcTemplate.queryForObject(
                newQuery,
                Long.class,
                vendorId,
                toTimestamp(start),
                toTimestamp(end));
    }

    @Override
    public Long getRepeatCustomers(
            String vendorId, LocalDate start, LocalDate end) {

        return jdbcTemplate.queryForObject(
                repeatQuery,
                Long.class,
                vendorId,
                toTimestamp(start),
                toTimestamp(end),
                toTimestamp(start));
    }

    @Override
    public Long getRetainedCustomers(
            String vendorId,
            LocalDate baseStart,
            LocalDate baseEnd,
            LocalDate activeStart,
            LocalDate activeEnd) {

        return jdbcTemplate.queryForObject(
                retainedQuery,
                Long.class,
                vendorId,
                toTimestamp(activeStart),
                toTimestamp(activeEnd),
                toTimestamp(baseStart),
                toTimestamp(baseEnd));
    }

    @Override
    public List<CustomerMonthlyCount> getMonthlyCustomerCounts(
            String vendorId, LocalDate start, LocalDate end) {

        return jdbcTemplate.query(
                monthlyTotalsQuery,
                new CustomerMonthlyCountRowMapper(),
                vendorId,
                toTimestamp(start),
                toTimestamp(end));
    }

    @Override
    public Map<LocalDate, Long> getWeeklyCustomerCounts(
            String vendorId, LocalDate start, LocalDate end) {

        return jdbcTemplate.query(
                weeklyTotalsQuery,
                rs -> {
                    Map<LocalDate, Long> result = new HashMap<>();

                    while (rs.next()) {
                        LocalDate weekStart =
                                rs.getDate("weekStart").toLocalDate();

                        Long totalCustomers =
                                rs.getLong("totalCustomers");

                        result.put(weekStart, totalCustomers);
                    }

                    return result;
                },
                vendorId,
                toTimestamp(start),
                toTimestamp(end));
    }
}
