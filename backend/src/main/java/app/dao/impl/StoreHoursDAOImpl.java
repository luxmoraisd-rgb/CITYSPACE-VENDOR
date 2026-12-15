
package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.StoreHoursDAO;
import app.entity.StoreHours;
import app.mapper.StoreHoursRowMapper;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
@PropertySource("classpath:sql.properties")
public class StoreHoursDAOImpl implements StoreHoursDAO {

    private final JdbcTemplate jdbcTemplate;

    private final StoreHoursRowMapper rowMapper = new StoreHoursRowMapper();

    @Value("${store.hours.saveOrUpdate}")
    private String saveOrUpdateQuery;

    @Value("${store.hours.findByVendorId}")
    private String findByVendorIdQuery;

    @Value("${store.hours.deleteByVendorId}")
    private String deleteByVendorIdQuery;

    @Override
    public int saveOrUpdate(StoreHours hours) {

        return jdbcTemplate.update(
            saveOrUpdateQuery,
            hours.getVendorId(),
            hours.getDayOfWeek(),
            hours.getOpeningTime(),
            hours.getClosingTime(),
            hours.isClosed()
        );
    }

    @Override
    public List<StoreHours> findByVendorId(String vendorId) {

        return jdbcTemplate.query(
            findByVendorIdQuery,
            rowMapper,
            vendorId
        );
    }

    @Override
    public int deleteByVendorId(String vendorId) {

        return jdbcTemplate.update(deleteByVendorIdQuery, vendorId);
    }
}