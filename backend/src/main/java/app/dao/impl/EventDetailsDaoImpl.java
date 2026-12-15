
package app.dao.impl;

import app.dao.EventDetailsDao;
import app.dto.EventDetailsRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.databind.ObjectMapper;

@Repository
public class EventDetailsDaoImpl implements EventDetailsDao {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    @Value("${events.update}")
    private String updateEventQuery;

    @Value("${events.exists}")
    private String eventExistsQuery;

    public EventDetailsDaoImpl(
            JdbcTemplate jdbcTemplate,
            ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public int updateEventDetails(
            String vendorId,
            EventDetailsRequest request) {

        try {
            String categoriesJson =
                    objectMapper.writeValueAsString(
                            request.eventCategories()
                    );

            int rowsUpdated = jdbcTemplate.update(
                    updateEventQuery,
                    request.eventName(),
                    request.totalEventCapacity(),
                    request.eventDescription(),
                    categoriesJson,
                    request.eventLocation(),
                    request.city(),
                    request.area(),
                    request.state(),
                    request.pinCode(),
                    request.latitude(),
                    request.longitude(),
                    request.startDate(),
                    request.endDate(),
                    request.totalDays(),
                    request.eventStartTime(),
                    request.eventEndTime(),
                    vendorId
            );

            if (rowsUpdated == 0) {
                Integer count = jdbcTemplate.queryForObject(
                        eventExistsQuery,
                        Integer.class,
                        vendorId
                );

                return count != null && count > 0 ? 1 : 0;
            }

            return rowsUpdated;

        } catch (Exception exception) {
            throw new RuntimeException(
                    "Failed to update event details",
                    exception
            );
        }
    }
}
