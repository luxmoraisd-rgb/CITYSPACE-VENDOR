
package app.dao.impl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.ActivityOverviewDao;
import app.dto.ActivityOverviewResponse;
import app.mapper.ActivityOverviewMapper;

@Repository
public class ActivityOverviewDaoImpl implements ActivityOverviewDao {

    private final JdbcTemplate jdbcTemplate;
    private final ActivityOverviewMapper activityOverviewMapper;

    @Value("${activity.overview.details}")
    private String overviewDetailsQuery;

    @Value("${activity.overview.details.all}")
    private String overviewDetailsAllQuery;

    @Value("${activity.overview.weekly}")
    private String weeklyParticipantsQuery;

    public ActivityOverviewDaoImpl(
            JdbcTemplate jdbcTemplate,
            ActivityOverviewMapper activityOverviewMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.activityOverviewMapper = activityOverviewMapper;
    }

    // GET - Retrieve all activity overviews
    @Override
    public List<ActivityOverviewResponse> getAllActivityOverviews() {

        return jdbcTemplate.query(
                overviewDetailsAllQuery,
                (rs, rowNum) -> {

                    String activityId = rs.getString("activity_id");

                    List<Map<String, Object>> weeklyRows =
                            jdbcTemplate.queryForList(
                                    weeklyParticipantsQuery,
                                    activityId,
                                    activityId
                            );

                    Map<String, Integer> weeklyParticipants =
                            activityOverviewMapper.mapWeeklyParticipants(
                                    weeklyRows
                            );

                    return activityOverviewMapper.mapOverview(
                            rs,
                            weeklyParticipants
                    );
                }
        );
    }

    // POST - Retrieve overview by activity ID
    @Override
    public ActivityOverviewResponse getActivityOverview(String activityId) {

        try {
            return jdbcTemplate.queryForObject(
                    overviewDetailsQuery,
                    (rs, rowNum) -> {

                        List<Map<String, Object>> weeklyRows =
                                jdbcTemplate.queryForList(
                                        weeklyParticipantsQuery,
                                        activityId,
                                        activityId
                                );

                        Map<String, Integer> weeklyParticipants =
                                activityOverviewMapper.mapWeeklyParticipants(
                                        weeklyRows
                                );

                        return activityOverviewMapper.mapOverview(
                                rs,
                                weeklyParticipants
                        );
                    },
                    activityId
            );

        } catch (EmptyResultDataAccessException ex) {
            throw new IllegalArgumentException(
                    "Activity not found for ID: " + activityId
            );
        }
    }
}
