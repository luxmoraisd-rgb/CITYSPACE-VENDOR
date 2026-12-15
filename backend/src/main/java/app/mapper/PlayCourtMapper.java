package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.PlayCourtResponse;

@Component
public class PlayCourtMapper implements RowMapper<PlayCourtResponse> {

    @Override
    public PlayCourtResponse mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        PlayCourtResponse response = new PlayCourtResponse();

        response.setCourtId(rs.getLong("id"));
        response.setCourtName(rs.getString("court_name"));
        response.setPricePerHour(rs.getBigDecimal("price_per_hour"));
        response.setPeakPrice(rs.getBigDecimal("peak_price"));
        response.setWeekendPrice(rs.getBigDecimal("weekend_price"));

        return response;
    }
}