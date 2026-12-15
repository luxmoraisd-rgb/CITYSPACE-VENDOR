package app.mapper;

import app.dto.PlayProfileSettingsResponse;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

@Component
public class PlayProfileSettingsMapper {

    private final ObjectMapper objectMapper;

    public PlayProfileSettingsMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public PlayProfileSettingsResponse mapToResponse(
            Map<String, Object> row) {

        PlayProfileSettingsResponse response =
                new PlayProfileSettingsResponse();

        response.setVendorId(getValue(row, "vendor_id"));
        response.setEmail(getValue(row, "email"));
        response.setPhone(getValue(row, "phone"));
        response.setVenueAddress(getValue(row, "venue_address"));

        response.setBusinessHours(
                mapBusinessHours(row.get("business_hours"))
        );

        response.setDashboardAccess(
                getValue(row, "dashboard_access")
        );

        return response;
    }

    private String getValue(Map<String, Object> row, String key) {

        Object value = row.get(key);

        return value != null ? value.toString() : null;
    }

    private List<String> mapBusinessHours(Object hours) {

        List<String> businessHours = new ArrayList<>();

        if (hours == null) {
            return businessHours;
        }

        try {

            String json = hours instanceof String
                    ? (String) hours
                    : objectMapper.writeValueAsString(hours);

            JsonNode root = objectMapper.readTree(json);

            Iterator<Map.Entry<String, JsonNode>> fields =
                    root.fields();

            while (fields.hasNext()) {

                Map.Entry<String, JsonNode> entry = fields.next();

                String day = entry.getKey();
                JsonNode value = entry.getValue();

                boolean closed =
                        value.path("closed").asBoolean(false)
                        || (value.has("available")
                        && !value.path("available").asBoolean());

                if (closed) {
                    businessHours.add(day + ": Closed");
                    continue;
                }

                String open = value.hasNonNull("open")
                        ? value.get("open").asText()
                        : value.path("startTime").asText("");

                String close = value.hasNonNull("close")
                        ? value.get("close").asText()
                        : value.path("endTime").asText("");

                if (!open.isBlank() && !close.isBlank()) {
                    businessHours.add(
                            day + ": " + open + " - " + close
                    );
                } else {
                    businessHours.add(day + ": Not specified");
                }
            }

        } catch (Exception e) {

            throw new IllegalArgumentException(
                    "Unable to read business hours", e
            );
        }

        return businessHours;
    }
}