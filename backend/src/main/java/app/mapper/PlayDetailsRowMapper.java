package app.mapper;

import app.entity.PlayDetails;
import org.springframework.jdbc.core.RowMapper;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PlayDetailsRowMapper implements RowMapper<PlayDetails> {

    @Override
    public PlayDetails mapRow(ResultSet rs, int rowNum) throws SQLException {

        PlayDetails play = new PlayDetails();

        play.setId(rs.getLong("id"));
        play.setVendorId(rs.getString("vendor_id"));
        play.setPlayName(rs.getString("play_name"));
        play.setPlayCategory(rs.getString("play_category"));
        play.setMinimumAge(rs.getInt("minimum_age"));
        play.setMaximumAge(rs.getInt("maximum_age"));
        play.setCapacity(rs.getInt("capacity"));
        play.setIndoorOutdoorType(rs.getString("indoor_outdoor_type"));
        play.setPlayDescription(rs.getString("play_description"));

        play.setAdultSupervisionRequired(rs.getString("adult_supervision_required"));
        play.setFirstAidAvailable(rs.getString("first_aid_available"));
        play.setTrainedStaffAvailable(rs.getString("trained_staff_available"));
        play.setSafetyInstructionsProvided(rs.getString("safety_instructions_provided"));
        play.setSafetyEquipment(rs.getString("safety_equipment"));

        play.setParkingAvailable(rs.getString("parking_available"));
        play.setRestroomsAvailable(rs.getString("restrooms_available"));
        play.setFoodAndBeveragesAvailable(rs.getString("food_and_beverages_available"));
        play.setSeatingAvailable(rs.getString("seating_available"));
        play.setBirthdayPartyBookingsAvailable(rs.getString("birthday_party_bookings_available"));
        play.setLockerFacilityAvailable(rs.getString("locker_facility_available"));
        play.setAccessibilityInformation(rs.getString("accessibility_information"));

        play.setStreetAddress(rs.getString("street_address"));
        play.setCity(rs.getString("city"));
        play.setArea(rs.getString("area"));
        play.setState(rs.getString("state"));
        play.setPinCode(rs.getString("pin_code"));
        play.setLatitude(rs.getBigDecimal("latitude"));
        play.setLongitude(rs.getBigDecimal("longitude"));
        play.setWeeklyAvailability(rs.getString("weekly_availability"));

        return play;
    }
}