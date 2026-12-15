
package app.dao.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.StoreOverviewDAO;
import app.entity.StoreOverviewResponse;
import app.mapper.StoreOverviewRowMapper;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class StoreOverviewDAOImpl implements StoreOverviewDAO {

    private final JdbcTemplate jdbcTemplate;

    private final StoreOverviewRowMapper rowMapper =
            new StoreOverviewRowMapper();

    @Value("${store.overview.totalProducts}")
    private String totalProductsQuery;

    @Value("${store.overview.totalCategories}")
    private String totalCategoriesQuery;

    @Value("${store.overview.storeName}")
    private String storeNameQuery;

    @Value("${store.overview.orderProcessingTime}")
    private String orderProcessingTimeQuery;

    @Value("${store.overview.daysOpen}")
    private String daysOpenQuery;

    @Value("${store.overview.findByVendorId}")
    private String findByVendorIdQuery;

    @Override
    public int getTotalProducts(String vendorId) {

        Integer count = jdbcTemplate.queryForObject(
                totalProductsQuery, Integer.class, vendorId);

        return count != null ? count : 0;
    }

    @Override
    public int getTotalCategories(String vendorId) {

        Integer count = jdbcTemplate.queryForObject(
                totalCategoriesQuery, Integer.class, vendorId);

        return count != null ? count : 0;
    }

    @Override
    public String getStoreName(String vendorId) {

        return jdbcTemplate.query(
                storeNameQuery,
                rs -> rs.next() ? rs.getString("store_name") : null,
                vendorId);
    }

    @Override
    public String getOrderProcessingTime(String vendorId) {

        return jdbcTemplate.query(
                orderProcessingTimeQuery,
                rs -> rs.next()
                        ? rs.getString("order_processing_time")
                        : null,
                vendorId);
    }

    @Override
    public int getDaysOpen(String vendorId) {

        Integer count = jdbcTemplate.queryForObject(
                daysOpenQuery, Integer.class, vendorId);

        return count != null ? count : 0;
    }

    @Override
    public StoreOverviewResponse getStoreOverview(String vendorId) {

        return jdbcTemplate.query(
                findByVendorIdQuery,
                rowMapper,
                vendorId
        ).stream().findFirst().orElse(null);
    }
}
