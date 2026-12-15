
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.RestaurantTable;

@Component
public class RestaurantTableRowMapper
        implements RowMapper<RestaurantTable> {

    @Override
    public RestaurantTable mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        RestaurantTable restaurantTable = new RestaurantTable();

        restaurantTable.setTableId(rs.getString("table_id"));
        restaurantTable.setVendorId(rs.getString("vendor_id"));
        restaurantTable.setTableNumber(rs.getString("table_number"));
        restaurantTable.setCapacity(rs.getInt("capacity"));
        restaurantTable.setTableStatus(rs.getString("table_status"));
        restaurantTable.setZoneName(rs.getString("zone_name"));

        return restaurantTable;
    }
}
