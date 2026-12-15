
package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import app.dto.ActivityPoliciesResponse;

@Component
public class ActivityPoliciesMapper
        implements RowMapper<ActivityPoliciesResponse> {

    @Override
    public ActivityPoliciesResponse mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        ActivityPoliciesResponse response =
                new ActivityPoliciesResponse();

        response.setActivityId(rs.getString("activity_id"));

        response.setInclusions(
                convertToList(rs.getString("inclusions")));

        response.setGuidelines(
                convertToList(rs.getString("guidelines")));

        response.setFreeCancellationHours(
                (Integer) rs.getObject("free_cancellation_hours"));

        response.setRefundPercentage(
                rs.getBigDecimal("refund_percentage"));

        return response;
    }

    private List<String> convertToList(String value) {

        if (value == null || value.isBlank()) {
            return List.of();
        }

        return Arrays.asList(value.split("\\|"));
    }
}
