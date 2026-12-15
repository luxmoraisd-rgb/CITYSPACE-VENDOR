package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import app.dto.PlayAmenitiesSafetyResponse;

@Component
public class PlayAmenitiesSafetyMapper
        implements RowMapper<PlayAmenitiesSafetyResponse> {

    private final ObjectMapper objectMapper;

    public PlayAmenitiesSafetyMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public PlayAmenitiesSafetyResponse mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        PlayAmenitiesSafetyResponse response =
                new PlayAmenitiesSafetyResponse();

        response.setVendorId(rs.getString("vendor_id"));
        response.setAdultSupervisionRequired(
                rs.getString("adult_supervision_required"));
        response.setFirstAidAvailable(
                rs.getString("first_aid_available"));
        response.setTrainedStaffAvailable(
                rs.getString("trained_staff_available"));
        response.setSafetyInstructionsProvided(
                rs.getString("safety_instructions_provided"));

        String equipmentJson = rs.getString("safety_equipment");

        try {
            if (equipmentJson == null || equipmentJson.isBlank()) {
                response.setSafetyEquipment(Collections.emptyList());
            } else {
                response.setSafetyEquipment(
                        objectMapper.readValue(
                                equipmentJson,
                                new TypeReference<List<String>>() {}
                        )
                );
            }
        } catch (Exception e) {
            throw new SQLException("Unable to read safety equipment JSON", e);
        }

        response.setParkingAvailable(rs.getString("parking_available"));
        response.setRestroomsAvailable(rs.getString("restrooms_available"));
        response.setFoodBeveragesAvailable(
                rs.getString("food_beverages_available"));
        response.setSeatingWaitingArea(
                rs.getString("seating_waiting_area"));
        response.setBirthdayPartyBookings(
                rs.getString("birthday_party_bookings"));
        response.setLockerFacility(rs.getString("locker_facility"));
        response.setAccessibilityInformation(
                rs.getString("accessibility_information"));

        String amenitiesJson = rs.getString("amenities_list");
        try {
            if (amenitiesJson == null || amenitiesJson.isBlank()) {
                response.setAmenities(Collections.emptyList());
            } else {
                response.setAmenities(
                        objectMapper.readValue(
                                amenitiesJson,
                                new TypeReference<List<String>>() {}
                        )
                );
            }
        } catch (Exception e) {
            response.setAmenities(Collections.emptyList());
        }

        response.setSuitableAges(rs.getString("suitable_ages"));

        return response;
    }
}