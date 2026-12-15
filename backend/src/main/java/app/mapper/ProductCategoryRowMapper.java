
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import app.entity.ProductCategory;

public class ProductCategoryRowMapper implements RowMapper<ProductCategory> {

    @Override
    public ProductCategory mapRow(ResultSet rs, int rowNum) throws SQLException {

        ProductCategory category = new ProductCategory();

        category.setCategoryId(rs.getString("category_id"));
        category.setVendorId(rs.getString("vendor_id"));
        category.setCategoryName(rs.getString("category_name"));
        category.setDescription(rs.getString("description"));
        try {
            category.setLocation(rs.getString("location"));
        } catch (SQLException ignored) {
        }
        try {
            category.setImage(rs.getString("image"));
        } catch (SQLException ignored) {
        }
        category.setStatus(rs.getString("status"));

        if (rs.getTimestamp("created_at") != null) {
            category.setCreatedAt(
                rs.getTimestamp("created_at").toLocalDateTime()
            );
        }

        return category;
    }
}