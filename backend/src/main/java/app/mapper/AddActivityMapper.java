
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

        response.setActivityId(rs.getString("id"));
        try {
            response.setVendorId(rs.getString("vendor_id"));
        } catch (SQLException ignored) {
        }
        response.setActivityTitle(rs.getString("name"));
        response.setCategory(rs.getString("category"));
        response.setDescription(rs.getString("description"));
        response.setVenue(rs.getString("venue"));
        response.setLocation(rs.getString("location"));
        response.setPrice(rs.getBigDecimal("price"));

        if (rs.getDate("date") != null) {
            response.setDate(rs.getDate("date").toLocalDate());
        }

        response.setDay(rs.getString("day"));
        response.setImage(rs.getString("image"));
        response.setTags(rs.getString("tags"));

        response.setDuration(toNullableInt(rs.getObject("duration")));
        response.setMinParticipants(toNullableInt(rs.getObject("min_participants")));
        response.setMaxParticipants(toNullableInt(rs.getObject("max_participants")));

        response.setMeetingPoint(rs.getString("meeting_point"));
        response.setLocationType(rs.getString("location_type"));

        return response;
    }

    private static Integer toNullableInt(Object value) {
        if (value == null) return null;
        if (value instanceof Number num) return num.intValue();
        String str = String.valueOf(value).trim();
        if (str.isEmpty()) return null;
        try {
            return Integer.valueOf(str);
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
