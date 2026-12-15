
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.UpcommingEvent;

@Component
public class UpcommingEventRowMapper
        implements RowMapper<UpcommingEvent> {

    @Override
    public UpcommingEvent mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        UpcommingEvent event = new UpcommingEvent();

        event.setId(rs.getString("id"));
        event.setVendorId(rs.getString("vendor_id"));
        event.setCategoryId(rs.getString("category_id"));
        event.setCategoryName(rs.getString("category_name"));
        event.setName(rs.getString("name"));
        event.setDescription(rs.getString("description"));

        if (rs.getDate("event_date") != null) {
            event.setEventDate(
                    rs.getDate("event_date").toLocalDate()
            );
        }

        event.setLocation(rs.getString("location"));
        event.setPrice(rs.getBigDecimal("price"));
        event.setImage(rs.getString("image"));
        event.setStatus(rs.getString("status"));

        event.setBookedSeats(rs.getInt("booked_seats"));
        event.setTotalSeats(rs.getInt("total_seats"));

        if (rs.getTimestamp("created_at") != null) {
            event.setCreatedAt(
                    rs.getTimestamp("created_at").toLocalDateTime()
            );
        }

        event.setCreatedBy(rs.getString("created_by"));

        double rating = rs.getDouble("rating");

        if (!rs.wasNull()) {
            event.setRating(rating);
        }

        return event;
    }
}
