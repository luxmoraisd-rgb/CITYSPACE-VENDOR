
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Arrays;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import app.entity.Event;

@Component
public class EventRowMapper implements RowMapper<Event> {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Event mapRow(ResultSet rs, int rowNum) throws SQLException {

        Event event = new Event();

        event.setId(rs.getString("id"));
        event.setVendorId(rs.getString("vendor_id"));
        event.setUserId(rs.getString("user_id"));

        event.setEventName(rs.getString("event_name"));
        event.setEventDate(rs.getString("event_date"));
        event.setEventLocation(rs.getString("event_location"));
        event.setEventDescription(rs.getString("event_description"));

        event.setEventImages(parseEventImages(rs.getString("event_images")));
        event.setEventTime(rs.getString("event_time"));
        event.setEventStatus(rs.getString("event_status"));

        event.setEventPrice(rs.getBigDecimal("event_price"));

        double latitude = rs.getDouble("latitude");
        event.setLatitude(rs.wasNull() ? null : latitude);

        event.setPhoneNo(rs.getString("phone_no"));

        double longitude = rs.getDouble("longitude");
        event.setLongitude(rs.wasNull() ? null : longitude);

        event.setCategoryId(rs.getString("category_id"));
        event.setCategoryName(rs.getString("category_name"));

        event.setSubcategoryId(rs.getString("subcategory_id"));
        event.setSubcategoryName(rs.getString("subcategory_name"));

        double rating = rs.getDouble("rating");
        event.setRating(rs.wasNull() ? null : rating);

        Timestamp createdAt = rs.getTimestamp("created_at");
        event.setCreatedAt(
                createdAt != null ? createdAt.toLocalDateTime() : null
        );

        event.setCreatedBy(rs.getString("created_by"));

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        event.setUpdatedAt(
                updatedAt != null ? updatedAt.toLocalDateTime() : null
        );

        event.setUpdatedBy(rs.getString("updated_by"));

        return event;
    }

    // Convert JSON string into List<String>
    private List<String> parseEventImages(String imagesJson) {

        if (imagesJson == null || imagesJson.isBlank()) {
            return Arrays.asList();
        }

        try {
            return objectMapper.readValue(
                    imagesJson,
                    new TypeReference<List<String>>() {}
            );
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(
                    "Error parsing event images JSON", e
            );
        }
    }
    
    
}
