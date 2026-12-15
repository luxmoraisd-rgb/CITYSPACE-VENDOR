package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.Map;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import app.dto.PlayOperatingHoursResponse;

@Component
public class PlayOperatingHoursMapper
        implements RowMapper<PlayOperatingHoursResponse> {

    private final ObjectMapper objectMapper;

    public PlayOperatingHoursMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public PlayOperatingHoursResponse mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        PlayOperatingHoursResponse response =
                new PlayOperatingHoursResponse();

        response.setVendorId(rs.getString("vendor_id"));

        String availabilityJson = rs.getString("weekly_availability");

        try {
            if (availabilityJson == null || availabilityJson.isBlank()) {
                response.setWeeklyAvailability(Collections.emptyMap());
            } else {
                Map<String, Object> availability =
                        objectMapper.readValue(
                                availabilityJson,
                                new TypeReference<Map<String, Object>>() {}
                        );

                response.setWeeklyAvailability(availability);
            }
        } catch (Exception e) {
            throw new SQLException(
                    "Unable to read weekly availability JSON", e);
        }

        return response;
    }
}