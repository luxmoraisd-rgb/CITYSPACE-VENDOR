
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import app.entity.StoreHours;

public class StoreHoursRowMapper implements RowMapper<StoreHours> {

    @Override
    public StoreHours mapRow(ResultSet rs, int rowNum) throws SQLException {

        StoreHours hours = new StoreHours();

        hours.setId(rs.getLong("id"));
        hours.setVendorId(rs.getString("vendor_id"));
        hours.setDayOfWeek(rs.getString("day_of_week"));

        if (rs.getTime("opening_time") != null) {
            hours.setOpeningTime(rs.getTime("opening_time").toLocalTime());
        }

        if (rs.getTime("closing_time") != null) {
            hours.setClosingTime(rs.getTime("closing_time").toLocalTime());
        }

        hours.setClosed(rs.getBoolean("is_closed"));

        if (rs.getTimestamp("updated_at") != null) {
            hours.setUpdatedAt(
                rs.getTimestamp("updated_at").toLocalDateTime()
            );
        }

        return hours;
    }
}