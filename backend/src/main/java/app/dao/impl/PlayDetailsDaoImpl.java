
package app.dao.impl;

import app.dao.PlayDetailsDao;
import app.dto.PlayDetailsRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.databind.ObjectMapper;

@Repository
public class PlayDetailsDaoImpl implements PlayDetailsDao {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    @Value("${play.update}")
    private String updateQuery;

    @Value("${play.exists}")
    private String existsQuery;

    public PlayDetailsDaoImpl(
            JdbcTemplate jdbcTemplate,
            ObjectMapper objectMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public int updatePlayDetails(
            String vendorId,
            PlayDetailsRequest request) {

        try {
            String safetyEquipmentJson =
                    objectMapper.writeValueAsString(
                            request.safetyEquipment()
                    );

            String weeklyAvailabilityJson =
                    objectMapper.writeValueAsString(
                            request.weeklyAvailability()
                    );

            return jdbcTemplate.update(
                    updateQuery,

                    request.playName(),
                    request.playCategory(),
                    request.minimumAge(),
                    request.maximumAge(),
                    request.capacity(),
                    request.indoorOutdoorType(),
                    request.playDescription(),

                    request.adultSupervisionRequired(),
                    request.firstAidAvailable(),
                    request.trainedStaffAvailable(),
                    request.safetyInstructionsProvided(),
                    safetyEquipmentJson,

                    request.parkingAvailable(),
                    request.restroomsAvailable(),
                    request.foodBeveragesAvailable(),
                    request.seatingWaitingArea(),
                    request.birthdayPartyBookings(),
                    request.lockerFacility(),
                    request.accessibilityInformation(),

                    request.streetAddress(),
                    request.city(),
                    request.area(),
                    request.state(),
                    request.pinCode(),
                    request.meetingPoint(),
                    request.latitude(),
                    request.longitude(),

                    weeklyAvailabilityJson,

                    vendorId
            );

        } catch (Exception e) {
            throw new RuntimeException(
                    "Error updating play details: " + e.getMessage(), e
            );
        }
    }

    @Override
    public boolean existsByVendorId(String vendorId) {

        Integer count = jdbcTemplate.queryForObject(
                existsQuery,
                Integer.class,
                vendorId
        );

        return count != null && count > 0;
    }
}
