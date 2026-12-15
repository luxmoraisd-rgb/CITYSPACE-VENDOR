
package app.dao.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.ProductDAO;
import app.entity.Product;
import app.mapper.ProductRowMapper;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
@PropertySource("classpath:sql.properties")
public class ProductDAOImpl implements ProductDAO {

    private final JdbcTemplate jdbcTemplate;

    private final ProductRowMapper rowMapper = new ProductRowMapper();

    @Value("${product.save}")
    private String saveQuery;

    @Value("${product.findAll}")
    private String findAllQuery;

    @Value("${product.findByProductId}")
    private String findByProductIdQuery;

    @Value("${product.findByVendorId}")
    private String findByVendorIdQuery;

    @Value("${product.update}")
    private String updateQuery;

    @Value("${product.delete}")
    private String deleteQuery;

    @Override
    public int save(Product product) {

        return jdbcTemplate.update(
                saveQuery,
                product.getProductId(),
                product.getVendorId(),
                product.getProductName(),
                product.getBrand(),
                product.getSku(),
                product.getPrice(),
                product.getOriginalPrice(),
                product.getStockQuantity(),
                product.getReorderLevel(),
                product.getStockStatus(),
                product.getSubcategory(),
                product.getProductLocation(),
                product.getDescription(),
                product.getTags(),
                product.getProductImage()
        );
    }

    @Override
    public List<Product> findAll() {
        return jdbcTemplate.query(findAllQuery, rowMapper);
    }

    @Override
    public Optional<Product> findByProductId(String productId) {

        List<Product> result = jdbcTemplate.query(
                findByProductIdQuery, rowMapper, productId
        );

        return result.stream().findFirst();
    }

    @Override
    public List<Product> findByVendorId(String vendorId) {

        return jdbcTemplate.query(
                findByVendorIdQuery, rowMapper, vendorId
        );
    }

    @Override
    public int update(Product product) {

        return jdbcTemplate.update(
                updateQuery,
                product.getVendorId(),
                product.getProductName(),
                product.getBrand(),
                product.getSku(),
                product.getPrice(),
                product.getOriginalPrice(),
                product.getStockQuantity(),
                product.getReorderLevel(),
                product.getStockStatus(),
                product.getSubcategory(),
                product.getProductLocation(),
                product.getDescription(),
                product.getTags(),
                product.getProductImage(),
                product.getProductId()
        );
    }

    @Override
    public int deleteByProductId(String productId) {
        return jdbcTemplate.update(deleteQuery, productId);
    }
}