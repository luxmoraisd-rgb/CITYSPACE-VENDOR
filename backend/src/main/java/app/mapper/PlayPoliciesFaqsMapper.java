package app.mapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import app.dto.PlayFaqDTO;
import app.dto.PlayPoliciesFaqsResponse;

@Component
public class PlayPoliciesFaqsMapper
        implements RowMapper<PlayPoliciesFaqsResponse> {

    private final ObjectMapper objectMapper;

    public PlayPoliciesFaqsMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public PlayPoliciesFaqsResponse mapRow(
            ResultSet rs, int rowNum) throws SQLException {

        PlayPoliciesFaqsResponse response =
                new PlayPoliciesFaqsResponse();

        response.setVendorId(rs.getString("vendor_id"));
        response.setCancellationPolicy(
                rs.getString("cancellation_policy"));
        response.setReschedulePolicy(
                rs.getString("reschedule_policy"));

        String faqJson = rs.getString("faqs");

        try {
            if (faqJson != null && !faqJson.isBlank()) {
                List<PlayFaqDTO> faqs = objectMapper.readValue(
                        faqJson,
                        new TypeReference<List<PlayFaqDTO>>() {}
                );

                response.setFaqs(faqs);
            } else {
                response.setFaqs(List.of());
            }
        } catch (Exception e) {
            throw new SQLException("Failed to parse FAQ JSON", e);
        }

        return response;
    }
}