
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.ActivitySlotResponse;

@Component
public class ActivitySlotMapper implements RowMapper<ActivitySlotResponse> {

    @Override
    public ActivitySlotResponse mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        ActivitySlotResponse response = new ActivitySlotResponse();

        response.setSlotId(rs.getString("slot_id"));
        response.setActivityId(rs.getString("activity_id"));

        if (rs.getDate("slot_date") != null) {
            response.setSlotDate(
                    rs.getDate("slot_date").toLocalDate());
        }

        if (rs.getTime("start_time") != null) {
            response.setStartTime(
                    rs.getTime("start_time").toLocalTime());
        }

        if (rs.getTime("end_time") != null) {
            response.setEndTime(
                    rs.getTime("end_time").toLocalTime());
        }

        response.setCapacity(
                (Integer) rs.getObject("capacity"));

        response.setAvailableSeats(
                (Integer) rs.getObject("available_seats"));

        response.setStatus(rs.getString("status"));

        return response;
    }
}
