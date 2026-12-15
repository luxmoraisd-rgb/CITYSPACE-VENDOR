
package app.dao.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.PropertySource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.ProductCategoryDAO;
import app.entity.ProductCategory;
import app.mapper.ProductCategoryRowMapper;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
@PropertySource("classpath:sql.properties")
public class ProductCategoryDAOImpl implements ProductCategoryDAO {

    private final JdbcTemplate jdbcTemplate;

    private final ProductCategoryRowMapper rowMapper =
            new ProductCategoryRowMapper();

    @Value("${product.category.save}")
    private String saveQuery;

    @Value("${product.category.findAll}")
    private String findAllQuery;

    @Value("${product.category.findByCategoryId}")
    private String findByCategoryIdQuery;

    @Value("${product.category.findByVendorId}")
    private String findByVendorIdQuery;

    @Value("${product.category.update}")
    private String updateQuery;

    @Value("${product.category.delete}")
    private String deleteQuery;

    @Override
    public int save(ProductCategory category) {
        String status = (category.getStatus() != null && !category.getStatus().isBlank())
                ? category.getStatus()
                : "ACTIVE";

        return jdbcTemplate.update(
                saveQuery,
                category.getCategoryId(),
                category.getVendorId(),
                category.getCategoryName(),
                category.getDescription(),
                category.getLocation(),
                status,
                category.getImage()
        );
    }

    @Override
    public List<ProductCategory> findAll() {
        return jdbcTemplate.query(findAllQuery, rowMapper);
    }

    @Override
    public Optional<ProductCategory> findByCategoryId(String categoryId) {

        List<ProductCategory> result =
                jdbcTemplate.query(findByCategoryIdQuery, rowMapper, categoryId);

        return result.stream().findFirst();
    }

    @Override
    public List<ProductCategory> findByVendorId(String vendorId) {
        return jdbcTemplate.query(findByVendorIdQuery, rowMapper, vendorId);
    }

    @Override
    public int update(ProductCategory category) {
        String status = (category.getStatus() != null && !category.getStatus().isBlank())
                ? category.getStatus()
                : "ACTIVE";

        return jdbcTemplate.update(
                updateQuery,
                category.getVendorId(),
                category.getCategoryName(),
                category.getDescription(),
                category.getLocation(),
                status,
                category.getImage(),
                category.getCategoryId()
        );
    }

    @Override
    public int deleteByCategoryId(String categoryId) {
        return jdbcTemplate.update(deleteQuery, categoryId);
    }
}