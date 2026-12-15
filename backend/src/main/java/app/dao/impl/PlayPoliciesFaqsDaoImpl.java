
package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import app.dao.PlayPoliciesFaqsDao;
import app.dto.PlayPoliciesFaqsRequest;
import app.dto.PlayPoliciesFaqsResponse;
import app.mapper.PlayPoliciesFaqsMapper;

@Repository
public class PlayPoliciesFaqsDaoImpl implements PlayPoliciesFaqsDao {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;
    private final PlayPoliciesFaqsMapper mapper;

    @Value("${play.policies.faqs.save}")
    private String saveQuery;

    @Value("${play.policies.faqs.get}")
    private String getQuery;

    public PlayPoliciesFaqsDaoImpl(
            JdbcTemplate jdbcTemplate,
            ObjectMapper objectMapper,
            PlayPoliciesFaqsMapper mapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
        this.mapper = mapper;
    }

    @Override
    public int savePolicies(PlayPoliciesFaqsRequest request) {

        try {
            String faqsJson = objectMapper.writeValueAsString(
                    request.getFaqs() == null
                            ? List.of()
                            : request.getFaqs()
            );

            return jdbcTemplate.update(
                    saveQuery,
                    request.getVendorId(),
                    request.getCancellationPolicy(),
                    request.getReschedulePolicy(),
                    faqsJson
            );

        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException(
                    "Failed to convert FAQs to JSON", e);
        }
    }

    @Override
    public PlayPoliciesFaqsResponse getPolicies(String vendorId) {

        try {
            return jdbcTemplate.queryForObject(
                    getQuery,
                    mapper,
                    vendorId
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }
}
