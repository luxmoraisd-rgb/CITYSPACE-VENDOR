package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.EventCategoryDao;
import app.dto.EventCategoryResponse;
import app.mapper.EventCategoryRowMapper;

@Repository
public class EventCategoryDaoImpl implements EventCategoryDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private EventCategoryRowMapper rowMapper;

    @Value("${event.category.create}")
    private String createCategorySql;

    @Value("${event.category.getLastId}")
    private String getLastCategoryIdSql;

    @Value("${event.category.getById}")
    private String getCategoryByIdSql;

    @Value("${event.category.getByIdAndVendor}")
    private String getCategoryByIdAndVendorSql;

    @Value("${event.category.getByVendor}")
    private String getCategoriesByVendorSql;

    @Value("${event.category.update}")
    private String updateCategorySql;

    @Value("${event.category.delete}")
    private String deleteCategorySql;

    // 1. CREATE EVENT CATEGORY
    @Override
    public int createCategory(
            String categoryId,
            String vendorId,
            String parentCategory,
            String name,
            String description,
            String location,
            String image,
            String status) {

        return jdbcTemplate.update(
                createCategorySql,
                categoryId,
                vendorId,
                parentCategory,
                name,
                description,
                location,
                image,
                status
        );
    }

    // 2. GET LAST EVENT CATEGORY ID
    @Override
    public String getLastEventCategoryId() {

        try {
            return jdbcTemplate.queryForObject(
                    getLastCategoryIdSql,
                    String.class
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // 3. GET CATEGORY BY ID
    @Override
    public EventCategoryResponse getCategoryById(String categoryId) {

        try {
            return jdbcTemplate.queryForObject(
                    getCategoryByIdSql,
                    rowMapper,
                    categoryId
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // 4. GET CATEGORY BY ID AND VENDOR
    @Override
    public EventCategoryResponse getCategoryByIdAndVendor(
            String categoryId,
            String vendorId) {

        try {
            return jdbcTemplate.queryForObject(
                    getCategoryByIdAndVendorSql,
                    rowMapper,
                    categoryId,
                    vendorId
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    // 5. GET CATEGORIES BY VENDOR
    @Override
    public List<EventCategoryResponse> getCategoriesByVendor(String vendorId) {

        return jdbcTemplate.query(
                getCategoriesByVendorSql,
                rowMapper,
                vendorId
        );
    }

    // 6. UPDATE EVENT CATEGORY
    @Override
    public int updateCategory(
            String categoryId,
            String vendorId,
            String name,
            String description,
            String location,
            String image,
            String status) {

        return jdbcTemplate.update(
                updateCategorySql,
                name,
                description,
                location,
                image,
                status,
                categoryId,
                vendorId
        );
    }

    // 7. DELETE EVENT CATEGORY
    @Override
    public int deleteCategory(String categoryId) {

        return jdbcTemplate.update(
                deleteCategorySql,
                categoryId
        );
    }
}
