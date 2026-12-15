
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import app.entity.Product;

public class ProductRowMapper implements RowMapper<Product> {

    @Override
    public Product mapRow(ResultSet rs, int rowNum) throws SQLException {

        Product product = new Product();

        product.setProductId(rs.getString("product_id"));
        product.setVendorId(rs.getString("vendor_id"));
        product.setProductName(rs.getString("product_name"));
        product.setBrand(rs.getString("brand"));
        product.setSku(rs.getString("sku"));
        product.setPrice(rs.getBigDecimal("price"));
        product.setOriginalPrice(rs.getBigDecimal("original_price"));
        product.setStockQuantity(rs.getInt("stock_quantity"));
        product.setReorderLevel(rs.getInt("reorder_level"));
        product.setStockStatus(rs.getString("stock_status"));
        product.setSubcategory(rs.getString("subcategory"));
        try {
            product.setProductLocation(rs.getString("product_location"));
        } catch (SQLException ignored) {
        }
        product.setDescription(rs.getString("description"));
        product.setTags(rs.getString("tags"));
        product.setProductImage(rs.getString("product_image"));

        if (rs.getTimestamp("created_at") != null) {
            product.setCreatedAt(
                rs.getTimestamp("created_at").toLocalDateTime()
            );
        }

        return product;
    }
}