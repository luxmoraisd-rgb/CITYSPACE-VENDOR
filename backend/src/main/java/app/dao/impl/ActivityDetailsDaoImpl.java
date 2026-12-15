
package app.dao.impl;

import app.dao.ActivityDetailsDao;
import app.dto.ActivityDetailsRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.databind.ObjectMapper;

@Repository
public class ActivityDetailsDaoImpl implements ActivityDetailsDao {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    @Value("${activity.details.update}")
    private String updateQuery;

    @Value("${activity.details.exists}")
    private String existsQuery;

    public ActivityDetailsDaoImpl(
            JdbcTemplate jdbcTemplate,
            ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public int updateActivityDetails(
            String vendorId,
            ActivityDetailsRequest request) {

        try {
            String subcategories =
                    objectMapper.writeValueAsString(
                            request.activitySubcategories()
                    );

            String weeklyAvailability =
                    objectMapper.writeValueAsString(
                            request.weeklyAvailability()
                    );

            int rowsUpdated = jdbcTemplate.update(
                    updateQuery,
                    request.activityName(),
                    request.activityCategory(),
                    request.mainCategory(),
                    subcategories,
                    request.providerType(),
                    request.suitableAgeRange(),
                    request.minimumParticipants(),
                    request.durationMinutes(),
                    request.maximumParticipants(),
                    request.activityDescription(),
                    request.locationType(),
                    request.streetAddress(),
                    request.city(),
                    request.area(),
                    request.state(),
                    request.pinCode(),
                    request.meetingPoint(),
                    request.latitude(),
                    request.longitude(),
                    weeklyAvailability,
                    vendorId
            );

            if (rowsUpdated == 0) {
                Integer count = jdbcTemplate.queryForObject(
                        existsQuery,
                        Integer.class,
                        vendorId
                );

                return count != null && count > 0 ? 1 : 0;
            }

            return rowsUpdated;

        } catch (Exception e) {
            throw new RuntimeException(
                    "Failed to update activity details", e
            );
        }
    }
}
