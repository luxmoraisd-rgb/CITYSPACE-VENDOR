package app.dao.impl;

import java.util.Collections;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import app.dao.PlayOperatingHoursDao;
import app.dto.PlayOperatingHoursRequest;
import app.dto.PlayOperatingHoursResponse;
import app.mapper.PlayOperatingHoursMapper;

@Repository
public class PlayOperatingHoursDaoImpl
        implements PlayOperatingHoursDao {

    private final JdbcTemplate jdbcTemplate;
    private final PlayOperatingHoursMapper mapper;
    private final ObjectMapper objectMapper;

    @Value("${play.operating.hours.get}")
    private String getQuery;

    @Value("${play.operating.hours.update}")
    private String updateQuery;

    public PlayOperatingHoursDaoImpl(
            JdbcTemplate jdbcTemplate,
            PlayOperatingHoursMapper mapper,
            ObjectMapper objectMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.mapper = mapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public PlayOperatingHoursResponse getOperatingHours(String vendorId) {
        List<PlayOperatingHoursResponse> results = jdbcTemplate.query(
                getQuery,
                mapper,
                vendorId
        );

        if (!results.isEmpty()) {
            return results.get(0);
        }

        PlayOperatingHoursResponse emptyResponse = new PlayOperatingHoursResponse();
        emptyResponse.setVendorId(vendorId);
        emptyResponse.setWeeklyAvailability(Collections.emptyMap());
        return emptyResponse;
    }

    @Override
    public int updateOperatingHours(
            PlayOperatingHoursRequest request) {

        String availabilityJson;

        try {
            availabilityJson = objectMapper.writeValueAsString(
                    request.getWeeklyAvailability()
            );
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(
                    "Unable to convert operating hours to JSON", e);
        }

        return jdbcTemplate.update(
                updateQuery,
                    request.getVendorId(),
                    availabilityJson
        );
    }
}
