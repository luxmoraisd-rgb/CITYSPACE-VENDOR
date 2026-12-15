package app.dao.impl;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.PlayProfileSettingsDao;
import app.dto.PlayProfileSettingsResponse;
import app.mapper.PlayProfileSettingsMapper;

@Repository
public class PlayProfileSettingsDaoImpl
        implements PlayProfileSettingsDao {

    private final JdbcTemplate jdbcTemplate;
    private final PlayProfileSettingsMapper mapper;

    @Value("${play.profile.settings.get}")
    private String getProfileSettingsQuery;

    public PlayProfileSettingsDaoImpl(
            JdbcTemplate jdbcTemplate,
            PlayProfileSettingsMapper mapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.mapper = mapper;
    }

    @Override
    public PlayProfileSettingsResponse getProfileSettings(String vendorId) {

        try {
            Map<String, Object> row = jdbcTemplate.queryForMap(
                    getProfileSettingsQuery, vendorId);

            return mapper.mapToResponse(row);

        } catch (org.springframework.dao.EmptyResultDataAccessException e) {
            return null;
        }
    }
}