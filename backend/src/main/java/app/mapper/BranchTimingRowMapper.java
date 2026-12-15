package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.BranchTimingResponse;


@Component
public class BranchTimingRowMapper
        implements RowMapper<BranchTimingResponse> {

    @Override
    public BranchTimingResponse mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        BranchTimingResponse response = new BranchTimingResponse();

        response.setTimingId(rs.getString("timing_id"));
        response.setBranchId(rs.getString("branch_id"));
        response.setDayOfWeek(rs.getString("day_of_week"));

        if (rs.getTime("opening_time") != null) {
            response.setOpeningTime(
                    rs.getTime("opening_time").toLocalTime());
        }

        if (rs.getTime("closing_time") != null) {
            response.setClosingTime(
                    rs.getTime("closing_time").toLocalTime());
        }

        response.setIsClosed(rs.getBoolean("is_closed"));

        return response;
    }
}
