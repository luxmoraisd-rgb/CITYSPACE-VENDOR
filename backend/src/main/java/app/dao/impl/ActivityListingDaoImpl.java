
package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.ActivityListingDao;
import app.dto.ActivityListingRequest;
import app.dto.ActivityListingResponse;
import app.mapper.ActivityListingMapper;

@Repository
public class ActivityListingDaoImpl implements ActivityListingDao {

    private final JdbcTemplate jdbcTemplate;
    private final ActivityListingMapper activityListingMapper;

    @Value("${activity.listing.get.all}")
    private String getAllActivitiesQuery;

    @Value("${activity.listing.search}")
    private String searchActivitiesQuery;

    public ActivityListingDaoImpl(
            JdbcTemplate jdbcTemplate,
            ActivityListingMapper activityListingMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.activityListingMapper = activityListingMapper;
    }

    // GET - Retrieve all activities
    @Override
    public List<ActivityListingResponse> getAllActivities() {

        return jdbcTemplate.query(
                getAllActivitiesQuery,
                activityListingMapper
        );
    }

    // POST - Search activities by title and/or category
    @Override
    public List<ActivityListingResponse> searchActivities(
            ActivityListingRequest request) {

        String activityTitle = request.getActivityTitle();
        String category = request.getCategory();

        String titleFilter =
                (activityTitle == null || activityTitle.isBlank())
                        ? null : "%" + activityTitle.trim() + "%";

        String categoryFilter =
                (category == null || category.isBlank())
                        ? null : category.trim();

        return jdbcTemplate.query(
                searchActivitiesQuery,
                activityListingMapper,
                titleFilter,
                titleFilter,
                categoryFilter,
                categoryFilter
        );
    }
}
