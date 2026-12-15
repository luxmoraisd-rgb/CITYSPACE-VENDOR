package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.BranchSpecialHoursResponse;

@Component
public class BranchSpecialHoursRowMapper
        implements RowMapper<BranchSpecialHoursResponse> {

    @Override
    public BranchSpecialHoursResponse mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        BranchSpecialHoursResponse response =
                new BranchSpecialHoursResponse();

        response.setSpecialHoursId(
                rs.getString("special_hours_id"));

        response.setBranchId(
                rs.getString("branch_id"));

        if (rs.getDate("special_date") != null) {
            response.setSpecialDate(
                    rs.getDate("special_date").toLocalDate());
        }

        if (rs.getTime("opening_time") != null) {
            response.setOpeningTime(
                    rs.getTime("opening_time").toLocalTime());
        }

        if (rs.getTime("closing_time") != null) {
            response.setClosingTime(
                    rs.getTime("closing_time").toLocalTime());
        }

        response.setIsClosed(rs.getBoolean("is_closed"));
        response.setReason(rs.getString("reason"));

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
