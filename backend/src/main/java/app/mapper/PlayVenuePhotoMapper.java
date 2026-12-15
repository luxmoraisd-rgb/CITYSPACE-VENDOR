package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.PlayVenuePhotoResponse;

@Component
public class PlayVenuePhotoMapper
        implements RowMapper<PlayVenuePhotoResponse> {

    @Override
    public PlayVenuePhotoResponse mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        PlayVenuePhotoResponse response =
                new PlayVenuePhotoResponse();

        response.setPhotoId(rs.getLong("id"));
        response.setImageName(rs.getString("image_name"));
        response.setImagePath(rs.getString("image_path"));

        if (rs.getTimestamp("uploaded_at") != null) {
            response.setUploadedAt(
                    rs.getTimestamp("uploaded_at").toLocalDateTime());
        }

        return response;
    }
}