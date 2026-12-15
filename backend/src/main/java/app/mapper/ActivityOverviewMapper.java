
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import app.dto.ActivityOverviewResponse;

@Component
public class ActivityOverviewMapper {

    public ActivityOverviewResponse mapOverview(
            ResultSet rs,
            Map<String, Integer> weeklyParticipants)
            throws SQLException {

        ActivityOverviewResponse response =
                new ActivityOverviewResponse();

        response.setTotalBookings(toInt(rs.getObject("total_bookings")));

        response.setActivityDuration(
                toInt(rs.getObject("duration"))
        );

        response.setMaxParticipants(
                toInt(rs.getObject("max_participants"))
        );

        response.setActivityType(
                rs.getString("activity_type")
        );

        response.setWeeklyParticipants(weeklyParticipants);

        return response;
    }

    public Map<String, Integer> mapWeeklyParticipants(
            List<Map<String, Object>> rows) {

        Map<String, Integer> weeklyParticipants =
                new LinkedHashMap<>();

        String[] days = {
            "Monday", "Tuesday", "Wednesday",
            "Thursday", "Friday", "Saturday", "Sunday"
        };

        for (String day : days) {
            weeklyParticipants.put(day, 0);
        }

        for (Map<String, Object> row : rows) {

            String day = (String) row.get("day_name");

            Number participants =
                    (Number) row.get("total_participants");

            if (day != null && participants != null) {
                weeklyParticipants.put(
                        day,
                        participants.intValue()
                );
            }
        }

        return weeklyParticipants;
    }

    private static int toInt(Object value) {
        if (value == null) {
            return 0;
        }
        if (value instanceof Number num) {
            return num.intValue();
        }
        String str = String.valueOf(value).trim();
        if (str.isEmpty()) {
            return 0;
        }
        try {
            return (int) Math.round(Double.parseDouble(str));
        } catch (NumberFormatException ex) {
            return 0;
        }
    }
}
