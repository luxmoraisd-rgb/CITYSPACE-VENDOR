

package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.DiningCategoryResponse;

@Component
public class CategoryRowMapper implements RowMapper<DiningCategoryResponse> {

    @Override
    public DiningCategoryResponse mapRow(ResultSet rs, int rowNum)
            throws SQLException {

        DiningCategoryResponse response = new DiningCategoryResponse();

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
