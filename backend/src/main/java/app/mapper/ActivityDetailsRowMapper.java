package app.mapper;

import app.entity.ActivityDetails;
import org.springframework.jdbc.core.RowMapper;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ActivityDetailsRowMapper implements RowMapper<ActivityDetails> {

    @Override
    public ActivityDetails mapRow(ResultSet rs, int rowNum) throws SQLException {

        ActivityDetails activity = new ActivityDetails();

        activity.setId(rs.getLong("id"));
        activity.setVendorId(rs.getString("vendor_id"));
        activity.setActivityName(rs.getString("activity_name"));
        activity.setActivityCategory(rs.getString("activity_category"));
        activity.setMainCategory(rs.getString("main_category"));
        activity.setActivitySubcategories(rs.getString("activity_subcategories"));
        activity.setProviderType(rs.getString("provider_type"));
        activity.setSuitableAgeRange(rs.getString("suitable_age_range"));
        activity.setMinimumParticipants(rs.getInt("minimum_participants"));
        activity.setDurationMinutes(rs.getInt("duration_minutes"));
        activity.setMaximumParticipants(rs.getInt("maximum_participants"));
        activity.setActivityDescription(rs.getString("activity_description"));
        activity.setLocationType(rs.getString("location_type"));
        activity.setStreetAddress(rs.getString("street_address"));
        activity.setCity(rs.getString("city"));
        activity.setArea(rs.getString("area"));
        activity.setState(rs.getString("state"));
        activity.setPinCode(rs.getString("pin_code"));
        activity.setLandmark(rs.getString("landmark"));
        activity.setLatitude(rs.getBigDecimal("latitude"));
        activity.setLongitude(rs.getBigDecimal("longitude"));
        activity.setWeeklyAvailability(rs.getString("weekly_availability"));

        return activity;
    }
}