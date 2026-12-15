
package app.dao.impl;

import java.sql.Time;
import java.util.List;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.ActivityWorkingHoursDao;
import app.dto.ActivityWorkingHoursRequest;
import app.dto.ActivityWorkingHoursResponse;
import app.mapper.ActivityWorkingHoursMapper;

@Repository
public class ActivityWorkingHoursDaoImpl
        implements ActivityWorkingHoursDao {

    private final JdbcTemplate jdbcTemplate;
    private final ActivityWorkingHoursMapper mapper;

    @Value("${activity.working.hours.create.table}")
    private String createTableQuery;

    @Value("${activity.working.hours.check.activity}")
    private String checkActivityQuery;

    @Value("${activity.working.hours.check.day}")
    private String checkDayQuery;

    @Value("${activity.working.hours.insert}")
    private String insertQuery;

    @Value("${activity.working.hours.update}")
    private String updateQuery;

    @Value("${activity.working.hours.get}")
    private String getQuery;

    public ActivityWorkingHoursDaoImpl(
            JdbcTemplate jdbcTemplate,
            ActivityWorkingHoursMapper mapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.mapper = mapper;
    }

    @PostConstruct
    public void ensureTableExists() {
        jdbcTemplate.execute(createTableQuery);
    }

    @Override
    public boolean activityExists(String activityId) {
        Integer count = jdbcTemplate.queryForObject(
                checkActivityQuery,
                Integer.class,
                activityId);
        return count != null && count > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<ActivityWorkingHoursResponse> saveWorkingHours(
            String activityId,
            List<ActivityWorkingHoursRequest> requests) {

        for (ActivityWorkingHoursRequest request : requests) {

            Time openTime = request.isClosed()
                    ? null : Time.valueOf(request.getOpenTime());

            Time closeTime = request.isClosed()
                    ? null : Time.valueOf(request.getCloseTime());

            Integer dayCount = jdbcTemplate.queryForObject(
                    checkDayQuery,
                    Integer.class,
                    activityId,
                    request.getDayOfWeek());

            if (dayCount != null && dayCount > 0) {

                jdbcTemplate.update(
                        updateQuery,
                        request.getDayOfWeek(),
                        openTime,
                        closeTime,
                        request.isClosed(),
                        activityId,
                        request.getDayOfWeek());

            } else {

                jdbcTemplate.update(
                        insertQuery,
                        activityId,
                        request.getDayOfWeek(),
                        openTime,
                        closeTime,
                        request.isClosed());
            }
        }

        return getWorkingHours(activityId);
    }

    @Override
    public List<ActivityWorkingHoursResponse> getWorkingHours(
            String activityId) {

        return jdbcTemplate.query(
                getQuery,
                mapper,
                activityId);
    }
}
