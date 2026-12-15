
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import app.entity.StoreOverviewResponse;

public class StoreOverviewRowMapper implements RowMapper<StoreOverviewResponse> {

    @Override
    public StoreOverviewResponse mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        StoreOverviewResponse response = new StoreOverviewResponse();

        response.setVendorId(rs.getString("vendor_id"));
        response.setStoreName(rs.getString("store_name"));
        response.setTotalProducts(rs.getInt("total_products"));
        response.setTotalCategories(rs.getInt("total_categories"));
        response.setOrderProcessingTime(
                rs.getString("order_processing_time"));
        response.setDaysOpen(rs.getInt("days_open"));

        return response;
    }
}
