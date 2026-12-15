package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.EventCategoryResponse;

@Component
public class EventCategoryRowMapper
        implements RowMapper<EventCategoryResponse> {

    @Override
    public EventCategoryResponse mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        EventCategoryResponse response =
                new EventCategoryResponse();

        response.setCategoryId(rs.getString("category_id"));
        response.setVendorId(rs.getString("vendor_id"));
        response.setName(rs.getString("category_name"));
        response.setDescription(rs.getString("description"));
        response.setLocation(rs.getString("location"));
        response.setImage(rs.getString("category_image"));
        response.setStatus(rs.getString("status"));

        return response;
    }
}