
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.ActivityListingResponse;

@Component
public class ActivityListingMapper
        implements RowMapper<ActivityListingResponse> {

    @Override
    public ActivityListingResponse mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        ActivityListingResponse response =
                new ActivityListingResponse();

        response.setActivityId(rs.getString("id"));
        response.setActivityTitle(rs.getString("name"));
        response.setCategory(rs.getString("category"));
        response.setDescription(rs.getString("description"));

        response.setDate(
                rs.getDate("date") != null
                        ? rs.getDate("date").toLocalDate()
                        : null
        );

        response.setDay(rs.getString("day"));
        response.setDuration(
                (Integer) rs.getObject("duration")
        );

        response.setVenue(rs.getString("venue"));
        response.setLocation(rs.getString("location"));
        response.setMeetingPoint(rs.getString("meeting_point"));

        response.setPrice(rs.getBigDecimal("price"));

        response.setImage(rs.getString("image"));
        response.setTags(rs.getString("tags"));

        response.setMinParticipants(
                (Integer) rs.getObject("min_participants")
        );

        response.setMaxParticipants(
                (Integer) rs.getObject("max_participants")
        );

        response.setLocationType(rs.getString("location_type"));

        return response;
    }
}
