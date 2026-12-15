
package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.PlayVenueProfileDao;
import app.dto.PlayVenueProfileRequest;
import app.dto.PlayVenueProfileResponse;
import app.mapper.PlayVenueProfileMapper;

@Repository
public class PlayVenueProfileDaoImpl implements PlayVenueProfileDao {

    private final JdbcTemplate jdbcTemplate;
    private final PlayVenueProfileMapper mapper;

    @Value("${play.venue.profile.get}")
    private String getProfileQuery;

    @Value("${play.venue.profile.update}")
    private String updateProfileQuery;

    public PlayVenueProfileDaoImpl(
            JdbcTemplate jdbcTemplate,
            PlayVenueProfileMapper mapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.mapper = mapper;
    }

    @Override
    public PlayVenueProfileResponse getProfile(String vendorId) {
        List<PlayVenueProfileResponse> rows = jdbcTemplate.query(
                getProfileQuery,
                mapper,
                vendorId
        );

        if (rows.isEmpty()) {
            PlayVenueProfileResponse empty = new PlayVenueProfileResponse();
            empty.setVendorId(vendorId);
            return empty;
        }
        return rows.get(0);
    }

    @Override
    @Transactional
    public int updateProfile(PlayVenueProfileRequest request) {
        String address = request.getAddress() != null ? request.getAddress().trim() : null;
        String area = null;
        String city = null;
        if (address != null && !address.isEmpty()) {
            String[] parts = address.split(",");
            if (parts.length >= 2) {
                city = parts[parts.length - 1].trim();
                area = parts[parts.length - 2].trim();
                if (city.matches("\\d{5,6}") && parts.length >= 3) {
                    city = parts[parts.length - 2].trim();
                    area = parts[parts.length - 3].trim();
                }
            } else {
                city = address;
            }
        }

        return jdbcTemplate.update(
                updateProfileQuery,
                request.getVendorId(),
                request.getVenueName(),
                request.getSport(),
                request.getVenueType(),
                request.getPhone(),
                address,
                area,
                city,
                request.getLatitude(),
                request.getLongitude(),
                request.getDescription()
        );
    }
}
