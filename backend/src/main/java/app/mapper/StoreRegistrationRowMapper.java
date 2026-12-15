
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import org.springframework.jdbc.core.RowMapper;

import app.entity.StoreRegistration;

public class StoreRegistrationRowMapper implements RowMapper<StoreRegistration> {

    @Override
    public StoreRegistration mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        StoreRegistration store = new StoreRegistration();

        store.setVendorId(rs.getString("vendor_id"));
        store.setCategoryId(rs.getString("category_id"));

        // Primary Contact
        store.setFirstName(rs.getString("first_name"));
        store.setLastName(rs.getString("last_name"));
        store.setPhoneNumber(rs.getString("phone_number"));
        store.setEmail(rs.getString("email"));

        // Business Details
        store.setStoreName(rs.getString("store_name"));
        store.setBusinessType(rs.getString("business_type"));
        store.setStoreDescription(rs.getString("store_description"));

        // Store Category
        store.setStoreCategory(rs.getString("store_category"));
        store.setMainCategory(rs.getString("main_category"));

        // Store Policies
        store.setOrderProcessingTime(rs.getString("order_processing_time"));
        store.setReturnPolicy(rs.getString("return_policy"));
        store.setReturnWindow(rs.getString("return_window"));
        store.setCancellationPolicy(rs.getString("cancellation_policy"));
        store.setGiftWrapping(rs.getString("gift_wrapping"));

        // Store Location
        store.setStreetAddress(rs.getString("street_address"));
        store.setAddressType(rs.getString("address_type"));
        store.setCity(rs.getString("city"));
        store.setArea(rs.getString("area"));
        store.setState(rs.getString("state"));
        store.setPostalCode(rs.getString("postal_code"));

        store.setLatitude(rs.getBigDecimal("latitude"));
        store.setLongitude(rs.getBigDecimal("longitude"));

        // Store Images
        store.setStoreLogo(rs.getString("store_logo"));

        // Created Date
        Timestamp timestamp = rs.getTimestamp("created_at");

        if (timestamp != null) {
            store.setCreatedAt(timestamp.toLocalDateTime());
        }

        return store;
    }
}
