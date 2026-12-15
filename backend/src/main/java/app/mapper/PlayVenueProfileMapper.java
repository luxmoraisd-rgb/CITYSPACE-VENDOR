
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.PlayVenueProfileResponse;

@Component
public class PlayVenueProfileMapper
        implements RowMapper<PlayVenueProfileResponse> {

    @Override
    public PlayVenueProfileResponse mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        PlayVenueProfileResponse response =
                new PlayVenueProfileResponse();

        response.setVendorId(rs.getString("vendor_id"));
        response.setVenueName(rs.getString("venue_name"));
        response.setSport(rs.getString("sport"));
        response.setVenueType(rs.getString("venue_type"));
        response.setPhone(rs.getString("phone"));
        response.setAddress(rs.getString("address"));

        response.setLatitude(
                rs.getObject("latitude") == null
                        ? null : rs.getDouble("latitude"));

        response.setLongitude(
                rs.getObject("longitude") == null
                        ? null : rs.getDouble("longitude"));

        response.setDescription(rs.getString("description"));

        return response;
    }
}
