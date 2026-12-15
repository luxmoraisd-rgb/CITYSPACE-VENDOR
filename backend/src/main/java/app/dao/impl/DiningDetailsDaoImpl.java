
package app.dao.impl;

import app.dao.DiningDetailsDao;
import app.dto.DiningDetailsRequest;
import app.entity.DiningDetails;
import app.mapper.DiningDetailsRowMapper;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.databind.ObjectMapper;

@Repository
public class DiningDetailsDaoImpl implements DiningDetailsDao {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    @Value("${dining.update}")
    private String updateDiningQuery;

    @Value("${dining.exists}")
    private String diningExistsQuery;

    @Value("${dining.get}")
    private String getDiningQuery;

    @Value("${dining.insert}")
    private String insertDiningQuery;

    public DiningDetailsDaoImpl(
            JdbcTemplate jdbcTemplate,
            ObjectMapper objectMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public DiningDetails getDiningDetails(String vendorId) {
        try {
            return jdbcTemplate.queryForObject(
                    getDiningQuery,
                    new DiningDetailsRowMapper(),
                    vendorId);
        } catch (EmptyResultDataAccessException exception) {
            return null;
        }
    }

    @Override
    public int updateDiningDetails(
            String vendorId,
            DiningDetailsRequest request) {

        try {

            String cuisineTypes =
                    objectMapper.writeValueAsString(
                            request.cuisineTypes());

            String diningServices =
                    objectMapper.writeValueAsString(
                            request.diningServices());

            String tableConfiguration =
                    objectMapper.writeValueAsString(
                            request.tableConfiguration());

            String openingDaysHours =
                    objectMapper.writeValueAsString(
                            request.openingDaysHours());

            int rowsUpdated = jdbcTemplate.update(
                    updateDiningQuery,
                    request.restaurantName(), request.restaurantType(),
                    request.airConditioning(), request.tableBookingCharges(),
                    request.businessDescription(), cuisineTypes,
                    request.foodPreference(), diningServices,
                    request.restaurantAddress(), request.city(), request.area(),
                    request.state(), request.pinCode(), request.latitude(),
                    request.longitude(), tableConfiguration, openingDaysHours,
                    request.restaurantLogo(),
                    vendorId);

            // Handle unchanged values
            if (rowsUpdated == 0) {

                Integer count = jdbcTemplate.queryForObject(
                        diningExistsQuery,
                        Integer.class,
                        vendorId
                );

                return count != null && count > 0 ? 1 : 0;
            }

            return rowsUpdated;

        } catch (Exception e) {

            throw new RuntimeException(
                    "Error updating Dining details", e);
        }
    }

    @Override
    public int insertDiningDetails(String vendorId, DiningDetailsRequest request) {
        try {
            String cuisineTypes = objectMapper.writeValueAsString(request.cuisineTypes());
            String diningServices = objectMapper.writeValueAsString(request.diningServices());
            String tableConfiguration = objectMapper.writeValueAsString(request.tableConfiguration());
            String openingDaysHours = objectMapper.writeValueAsString(request.openingDaysHours());

            return jdbcTemplate.update(
                    insertDiningQuery,
                    vendorId, request.restaurantName(), request.restaurantType(),
                    request.airConditioning(), request.tableBookingCharges(),
                    request.businessDescription(), cuisineTypes,
                    request.foodPreference(), diningServices,
                    request.restaurantAddress(), request.city(), request.area(),
                    request.state(), request.pinCode(), request.latitude(),
                    request.longitude(), tableConfiguration, openingDaysHours,
                    request.restaurantLogo());
        } catch (Exception exception) {
            throw new RuntimeException("Error creating Dining details", exception);
        }
    }
}
