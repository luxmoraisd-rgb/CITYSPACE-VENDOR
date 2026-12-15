package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.PlayTimeSlotResponse;

@Component
public class PlayTimeSlotMapper implements RowMapper<PlayTimeSlotResponse> {

    @Override
    public PlayTimeSlotResponse mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        PlayTimeSlotResponse response = new PlayTimeSlotResponse();

        response.setSlotId(rs.getLong("id"));
        response.setCourtId(rs.getLong("court_id"));
        response.setSlotDate(rs.getDate("slot_date").toLocalDate());
        response.setStartTime(rs.getTime("start_time").toLocalTime());
        response.setEndTime(rs.getTime("end_time").toLocalTime());
        response.setPrice(rs.getBigDecimal("price"));
        response.setAvailability(rs.getString("availability"));

        return response;
    }
}