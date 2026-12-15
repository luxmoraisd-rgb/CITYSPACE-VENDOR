
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.ActivityWorkingHoursResponse;

@Component
public class ActivityWorkingHoursMapper
        implements RowMapper<ActivityWorkingHoursResponse> {

    @Override
    public ActivityWorkingHoursResponse mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        ActivityWorkingHoursResponse response =
                new ActivityWorkingHoursResponse();

        response.setWorkingHoursId(rs.getLong("working_hours_id"));
        response.setActivityId(rs.getString("activity_id"));
        response.setDayOfWeek(rs.getString("day_of_week"));

        if (rs.getTime("open_time") != null) {
            response.setOpenTime(
                    rs.getTime("open_time").toLocalTime());
        }

        if (rs.getTime("close_time") != null) {
            response.setCloseTime(
                    rs.getTime("close_time").toLocalTime());
        }

        response.setClosed(rs.getBoolean("closed"));

        return response;
    }
}
