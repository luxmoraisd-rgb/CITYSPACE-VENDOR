
package app.dao.impl;

import java.util.List;
import java.util.stream.Collectors;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.ActivityPoliciesDao;
import app.dto.ActivityPoliciesRequest;
import app.dto.ActivityPoliciesResponse;
import app.mapper.ActivityPoliciesMapper;

@Repository
public class ActivityPoliciesDaoImpl implements ActivityPoliciesDao {

    private final JdbcTemplate jdbcTemplate;
    private final ActivityPoliciesMapper activityPoliciesMapper;

    @Value("${activity.policies.create.table}")
    private String createTableQuery;

    @Value("${activity.policies.save}")
    private String savePoliciesQuery;

    @Value("${activity.policies.get.by.id}")
    private String getPoliciesByActivityIdQuery;

    public ActivityPoliciesDaoImpl(
            JdbcTemplate jdbcTemplate,
            ActivityPoliciesMapper activityPoliciesMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.activityPoliciesMapper = activityPoliciesMapper;
    }

    @PostConstruct
    public void ensureTableExists() {
        jdbcTemplate.execute(createTableQuery);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ActivityPoliciesResponse savePolicies(
            ActivityPoliciesRequest request) {

        String inclusions = convertToString(request.getInclusions());
        String guidelines = convertToString(request.getGuidelines());

        jdbcTemplate.update(
                savePoliciesQuery,
                request.getActivityId(),
                inclusions,
                guidelines,
                request.getFreeCancellationHours(),
                request.getRefundPercentage()
        );

        ActivityPoliciesResponse response = new ActivityPoliciesResponse();
        response.setActivityId(request.getActivityId());
        response.setInclusions(request.getInclusions());
        response.setGuidelines(request.getGuidelines());
        response.setFreeCancellationHours(
                request.getFreeCancellationHours());
        response.setRefundPercentage(request.getRefundPercentage());
        response.setMessage("Activity policies saved successfully.");

        return response;
    }

    @Override
    public ActivityPoliciesResponse getPoliciesByActivityId(
            String activityId) {

        List<ActivityPoliciesResponse> results = jdbcTemplate.query(
                getPoliciesByActivityIdQuery,
                activityPoliciesMapper,
                activityId
        );

        if (results.isEmpty()) {
            return null;
        }

        return results.get(0);
    }

    private String convertToString(List<String> values) {
        if (values == null || values.isEmpty()) {
            return null;
        }

        return values.stream()
                .collect(Collectors.joining("|"));
    }
}
