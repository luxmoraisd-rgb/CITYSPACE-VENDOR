
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.entity.StorePhoto;

@Component
public class StorePhotoRowMapper implements RowMapper<StorePhoto> {

    @Override
    public StorePhoto mapRow(ResultSet rs, int rowNum) throws SQLException {

        StorePhoto photo = new StorePhoto();

        photo.setPhotoId(rs.getString("photo_id"));
        photo.setVendorId(rs.getString("vendor_id"));
        photo.setPhotoUrl(rs.getString("photo_url"));
        photo.setPhotoType(rs.getString("photo_type"));
        photo.setDisplayOrder(rs.getInt("display_order"));
        photo.setStatus(rs.getString("status"));

        if (rs.getTimestamp("created_at") != null) {
            photo.setCreatedAt(
                rs.getTimestamp("created_at").toLocalDateTime()
            );
        }

        // Cloudinary Metadata
        photo.setOriginalFilename(rs.getString("original_filename"));
        photo.setPublicId(rs.getString("public_id"));
        photo.setFileFormat(rs.getString("file_format"));
        photo.setFileSizeBytes(
            rs.getObject("file_size_bytes", Long.class)
        );
        photo.setImageWidth(
            rs.getObject("image_width", Integer.class)
        );
        photo.setImageHeight(
            rs.getObject("image_height", Integer.class)
        );

        return photo;
    }
}
