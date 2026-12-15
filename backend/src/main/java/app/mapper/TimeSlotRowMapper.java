package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.TimeSlot;

@Component
public class TimeSlotRowMapper implements RowMapper<TimeSlot> {

    @Override
    public TimeSlot mapRow(
            ResultSet rs,
            int rowNum) throws SQLException {

        TimeSlot timeSlot = new TimeSlot();

        timeSlot.setSlotId(rs.getString("slot_id"));
        timeSlot.setVendorId(rs.getString("vendor_id"));
        timeSlot.setDayOfWeek(rs.getString("day_of_week"));
        try {
            rs.findColumn("slot_date");
            timeSlot.setSlotDate(rs.getString("slot_date"));
        } catch (SQLException ignored) {
        }
        timeSlot.setSlotStartTime(rs.getString("slot_start_time"));
        timeSlot.setSlotEndTime(rs.getString("slot_end_time"));
        timeSlot.setStatus(rs.getString("status"));

        return timeSlot;
    }
}
