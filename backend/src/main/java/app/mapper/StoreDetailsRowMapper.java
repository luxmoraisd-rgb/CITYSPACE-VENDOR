
package app.mapper;

import app.entity.StoreDetails;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

public class StoreDetailsRowMapper implements RowMapper<StoreDetails> {

    @Override
    public StoreDetails mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        StoreDetails store = new StoreDetails();

        store.setId(rs.getLong("id"));
        store.setVendorId(rs.getString("vendor_id"));
        store.setStoreName(rs.getString("store_name"));
        store.setStoreCategory(rs.getString("store_category"));
        store.setStoreDescription(rs.getString("store_description"));

        store.setStreetAddress(rs.getString("street_address"));
        store.setCity(rs.getString("city"));
        store.setArea(rs.getString("area"));
        store.setState(rs.getString("state"));
        store.setPinCode(rs.getString("pin_code"));

        store.setLatitude(rs.getBigDecimal("latitude"));
        store.setLongitude(rs.getBigDecimal("longitude"));

        store.setWeeklyAvailability(
                rs.getString("weekly_availability")
        );

        return store;
    }
}
