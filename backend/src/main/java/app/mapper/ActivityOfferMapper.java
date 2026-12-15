
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.ActivityOfferResponse;

@Component
public class ActivityOfferMapper implements RowMapper<ActivityOfferResponse> {

    @Override
    public ActivityOfferResponse mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        ActivityOfferResponse response = new ActivityOfferResponse();

        response.setOfferId(rs.getLong("offer_id"));

        response.setActivityId(rs.getString("activity_id"));

        response.setOfferTitle(rs.getString("offer_title"));

        response.setDescription(rs.getString("description"));

        if (rs.getDate("start_date") != null) {
            response.setStartDate(
                    rs.getDate("start_date").toLocalDate());
        }

        if (rs.getDate("end_date") != null) {
            response.setEndDate(
                    rs.getDate("end_date").toLocalDate());
        }

        response.setSlotsLeft(rs.getInt("slots_left"));

        response.setBookingRequired(
                rs.getBoolean("booking_required"));

        response.setStatus(rs.getString("status"));

        if (rs.getTimestamp("created_at") != null) {
            response.setCreatedAt(
                    rs.getTimestamp("created_at").toLocalDateTime());
        }

        if (rs.getTimestamp("updated_at") != null) {
            response.setUpdatedAt(
                    rs.getTimestamp("updated_at").toLocalDateTime());
        }

        return response;
    }
}
