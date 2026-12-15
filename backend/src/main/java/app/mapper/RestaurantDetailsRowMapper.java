
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import app.entity.RestaurantDetails;

@Component
public class RestaurantDetailsRowMapper
        implements RowMapper<RestaurantDetails> {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public RestaurantDetails mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        RestaurantDetails details = new RestaurantDetails();

        details.setDetailsId(rs.getString("details_id"));
        details.setId(rs.getString("id"));

        details.setCuisine(
                fromJson(rs.getString("cuisine")));

        details.setFacilities(
                fromJson(rs.getString("facilities")));

        details.setMenuImages(
                fromJson(rs.getString("menu_images")));

        details.setCreatedAt(
                rs.getTimestamp("created_at") == null
                        ? null
                        : rs.getTimestamp("created_at").toLocalDateTime());

        details.setCreatedBy(rs.getString("created_by"));

        details.setUpdatedAt(
                rs.getTimestamp("updated_at") == null
                        ? null
                        : rs.getTimestamp("updated_at").toLocalDateTime());

        details.setUpdatedBy(rs.getString("updated_by"));

        return details;
    }

    private List<String> fromJson(String json) {

        if (json == null || json.isBlank()) {
            return List.of();
        }

        try {
            return objectMapper.readValue(
                    json,
                    new TypeReference<List<String>>() {}
            );

        } catch (Exception e) {
            throw new RuntimeException(
                    "Error converting JSON to List", e);
        }
    }
}
