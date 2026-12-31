
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.AddActivityResponse;

@Component
public class AddActivityMapper implements RowMapper<AddActivityResponse> {

    @Override
    public AddActivityResponse mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        AddActivityResponse response = new AddActivityResponse();

        // Activity and vendor details
        response.setActivityId(rs.getString("id"));
        response.setVendorId(rs.getString("vendor_id"));

        // Basic activity details
        response.setActivityTitle(rs.getString("name"));
        response.setCategory(rs.getString("category"));
        response.setDescription(rs.getString("description"));
        response.setTags(rs.getString("tags"));

        // Location details
        response.setVenue(rs.getString("venue"));
        response.setLocation(rs.getString("location"));
        response.setMeetingPoint(rs.getString("meeting_point"));
        response.setLocationType(rs.getString("location_type"));

        // Pricing
        response.setPrice(rs.getBigDecimal("price"));

        // Date and day
        java.sql.Date sqlDate = rs.getDate("date");

        if (sqlDate != null) {
            response.setDate(sqlDate.toLocalDate());
        }

        response.setDay(rs.getString("day"));

        // Activity image
        response.setImage(rs.getString("image"));

        // Duration and participants
        response.setDuration(toNullableInt(rs.getObject("duration")));
        response.setMinParticipants(
                toNullableInt(rs.getObject("min_participants")));
        response.setMaxParticipants(
                toNullableInt(rs.getObject("max_participants")));

        return response;
    }

    private static Integer toNullableInt(Object value) {

        if (value == null) {
            return null;
        }

        if (value instanceof Number num) {
            return num.intValue();
        }

        String str = String.valueOf(value).trim();

        if (str.isEmpty()) {
            return null;
        }

        try {
            return Integer.valueOf(str);
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
