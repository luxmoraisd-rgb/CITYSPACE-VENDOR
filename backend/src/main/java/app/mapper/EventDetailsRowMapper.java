
package app.mapper;

import app.entity.EventDetails;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

public class EventDetailsRowMapper implements RowMapper<EventDetails> {

    @Override
    public EventDetails mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        EventDetails event = new EventDetails();

        event.setId(rs.getLong("id"));
        event.setVendorId(rs.getString("vendor_id"));
        event.setEventName(rs.getString("event_name"));
        event.setTotalEventCapacity(rs.getInt("total_event_capacity"));
        event.setEventDescription(rs.getString("event_description"));
        event.setEventCategories(rs.getString("event_categories"));

        event.setEventLocation(rs.getString("event_location"));
        event.setCity(rs.getString("city"));
        event.setArea(rs.getString("area"));
        event.setState(rs.getString("state"));
        event.setPinCode(rs.getString("pin_code"));

        event.setLatitude(rs.getBigDecimal("latitude"));
        event.setLongitude(rs.getBigDecimal("longitude"));

        event.setStartDate(rs.getDate("start_date").toLocalDate());
        event.setEndDate(rs.getDate("end_date").toLocalDate());

        event.setTotalDays(rs.getInt("total_days"));
        event.setEventStartTime(rs.getTime("event_start_time").toLocalTime());
        event.setEventEndTime(rs.getTime("event_end_time").toLocalTime());

        return event;
    }
}
