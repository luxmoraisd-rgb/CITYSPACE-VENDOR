package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.ActivityTicketCategoryResponse;

@Component
public class ActivityTicketCategoryMapper
        implements RowMapper<ActivityTicketCategoryResponse> {

    @Override
    public ActivityTicketCategoryResponse mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        ActivityTicketCategoryResponse response =
                new ActivityTicketCategoryResponse();

        response.setId(rs.getString("id"));
        response.setActivityId(rs.getString("activity_id"));
        response.setActivityName(rs.getString("activity_name"));
        response.setTier(rs.getString("tier"));
        response.setPrice(rs.getBigDecimal("price"));
        response.setCapacity((Integer) rs.getObject("capacity"));
        response.setAvailableCapacity((Integer) rs.getObject("available_capacity"));
        response.setPerks(rs.getString("perks"));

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