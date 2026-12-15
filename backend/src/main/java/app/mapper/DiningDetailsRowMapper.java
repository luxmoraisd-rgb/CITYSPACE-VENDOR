
package app.mapper;

import app.entity.DiningDetails;

import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class DiningDetailsRowMapper
        implements RowMapper<DiningDetails> {

    @Override
    public DiningDetails mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        DiningDetails dining = new DiningDetails();

        dining.setId(rs.getLong("id"));
        dining.setVendorId(rs.getString("vendor_id"));
        dining.setRestaurantName(
                rs.getString("restaurant_name"));
        dining.setRestaurantType(
                rs.getString("restaurant_type"));
        dining.setAirConditioning(
                rs.getString("air_conditioning"));
        dining.setTableBookingCharges(
                rs.getBigDecimal("table_booking_charges"));
        dining.setBusinessDescription(
                rs.getString("business_description"));
        dining.setCuisineTypes(
                rs.getString("cuisine_types"));
        dining.setFoodPreference(
                rs.getString("food_preference"));
        dining.setDiningServices(
                rs.getString("dining_services"));
        dining.setRestaurantAddress(
                rs.getString("restaurant_address"));
        dining.setCity(rs.getString("city"));
        dining.setArea(rs.getString("area"));
        dining.setState(rs.getString("state"));
        dining.setPinCode(rs.getString("pin_code"));
        dining.setLatitude(rs.getBigDecimal("latitude"));
        dining.setLongitude(rs.getBigDecimal("longitude"));
        dining.setTableConfiguration(
                rs.getString("table_configuration"));
        dining.setOpeningDaysHours(
                rs.getString("opening_days_hours"));
        try {
            dining.setRestaurantLogo(rs.getString("restaurant_logo"));
        } catch (SQLException ignored) {
        }

        return dining;
    }
}


