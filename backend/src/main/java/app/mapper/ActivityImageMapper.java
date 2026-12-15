
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.ActivityImageResponse;

@Component
public class ActivityImageMapper implements RowMapper<ActivityImageResponse> {

    @Override
    public ActivityImageResponse mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        ActivityImageResponse response = new ActivityImageResponse();

        response.setImageId(rs.getLong("image_id"));
        response.setActivityId(rs.getString("activity_id"));
        response.setImageUrl(rs.getString("image_url"));

        if (rs.getTimestamp("created_at") != null) {
            response.setCreatedAt(
                    rs.getTimestamp("created_at").toLocalDateTime());
        }

        return response;
    }
}
