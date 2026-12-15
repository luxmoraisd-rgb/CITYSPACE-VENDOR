
package app.dao.impl;

import app.dao.StoreDetailsDao;
import app.dto.StoreDetailsRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.databind.ObjectMapper;

@Repository
public class StoreDetailsDaoImpl implements StoreDetailsDao {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    @Value("${stores.update}")
    private String updateStoreQuery;

    @Value("${stores.exists}")
    private String storeExistsQuery;

    public StoreDetailsDaoImpl(
            JdbcTemplate jdbcTemplate,
            ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public int updateStoreDetails(
            String vendorId,
            StoreDetailsRequest request) {

        try {
            String subcategoriesJson =
                    objectMapper.writeValueAsString(
                            request.subcategories()
                    );

            String workingDaysHoursJson =
                    objectMapper.writeValueAsString(
                            request.workingDaysHours()
                    );

            int rowsUpdated = jdbcTemplate.update(
                    updateStoreQuery,
                    request.storeName(),
                    request.businessType(),
                    request.storeDescription(),
                    request.storeCategory(),
                    request.mainCategory(),
                    subcategoriesJson,
                    request.orderProcessingTime(),
                    request.returnPolicy(),
                    request.cancellationPolicy(),
                    request.giftWrapping(),
                    request.streetAddress(),
                    request.addressType(),
                    request.city(),
                    request.area(),
                    request.state(),
                    request.postalCode(),
                    request.latitude(),
                    request.longitude(),
                    workingDaysHoursJson,
                    request.storeLogo(),
                    vendorId
            );

            if (rowsUpdated == 0) {
                Integer count = jdbcTemplate.queryForObject(
                        storeExistsQuery,
                        Integer.class,
                        vendorId
                );

                return count != null && count > 0 ? 1 : 0;
            }

            return rowsUpdated;

        } catch (Exception exception) {
            throw new RuntimeException(
                    "Failed to update store details",
                    exception
            );
        }
    }
}
