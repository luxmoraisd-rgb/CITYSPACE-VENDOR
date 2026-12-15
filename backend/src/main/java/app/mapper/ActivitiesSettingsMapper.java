
package app.mapper;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.ActivitiesSettingsResponse;

@Component
public class ActivitiesSettingsMapper {

    public RowMapper<ActivitiesSettingsResponse.ContactInformation>
            contactInformationMapper() {

        return (rs, rowNum) -> {
            ActivitiesSettingsResponse.ContactInformation contact =
                    new ActivitiesSettingsResponse.ContactInformation();

            contact.setEmail(rs.getString("email"));
            contact.setPhone(rs.getString("phone"));

            return contact;
        };
    }

    public RowMapper<ActivitiesSettingsResponse.BusinessLocation>
            businessLocationMapper() {

        return (rs, rowNum) -> {
            ActivitiesSettingsResponse.BusinessLocation location =
                    new ActivitiesSettingsResponse.BusinessLocation();

            String addressLine1 = rs.getString("address_line1");
            String addressLine2 = rs.getString("address_line2");

            String address = addressLine1;

            if (addressLine2 != null && !addressLine2.isBlank()) {
                address = (address == null || address.isBlank())
                        ? addressLine2
                        : address + ", " + addressLine2;
            }

            location.setAddress(address);
            location.setCity(rs.getString("city"));

            return location;
        };
    }

    public RowMapper<ActivitiesSettingsResponse.BusinessHours>
            businessHoursMapper() {

        return (rs, rowNum) -> {
            ActivitiesSettingsResponse.BusinessHours hours =
                    new ActivitiesSettingsResponse.BusinessHours();

            hours.setDay(rs.getString("day_of_week"));

            java.sql.Time openTime = rs.getTime("open_time");
            java.sql.Time closeTime = rs.getTime("close_time");

            hours.setOpenTime(
                    openTime != null
                            ? openTime.toLocalTime().toString()
                            : null
            );

            hours.setCloseTime(
                    closeTime != null
                            ? closeTime.toLocalTime().toString()
                            : null
            );

            hours.setClosed(rs.getBoolean("closed"));

            return hours;
        };
    }
}
