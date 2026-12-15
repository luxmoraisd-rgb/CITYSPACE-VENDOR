package app.dao.impl;

import java.util.List;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.ActivityTicketCategoryDao;
import app.dto.ActivityTicketCategoryRequest;
import app.dto.ActivityTicketCategoryResponse;
import app.mapper.ActivityTicketCategoryMapper;

@Repository
public class ActivityTicketCategoryDaoImpl
        implements ActivityTicketCategoryDao {

    private final JdbcTemplate jdbcTemplate;
    private final ActivityTicketCategoryMapper mapper;

    @Value("${activity.ticket.category.create.table}")
    private String createTableQuery;

    @Value("${activity.ticket.category.check.availableCapacityColumn}")
    private String checkAvailableCapacityColumnQuery;

    @Value("${activity.ticket.category.add.availableCapacityColumn}")
    private String addAvailableCapacityColumnQuery;

    @Value("${activity.ticket.category.backfill.availableCapacity}")
    private String backfillAvailableCapacityQuery;

    @Value("${activity.ticket.category.modify.availableCapacityColumn}")
    private String modifyAvailableCapacityColumnQuery;

    @Value("${activity.ticket.category.get.all}")
    private String getAllQuery;

    @Value("${activity.ticket.category.get.by.activity}")
    private String getByActivityQuery;

    @Value("${activity.ticket.category.get.by.id}")
    private String getByIdQuery;

    @Value("${activity.ticket.category.create}")
    private String createQuery;

    @Value("${activity.ticket.category.update}")
    private String updateQuery;

    @Value("${activity.ticket.category.delete}")
    private String deleteQuery;

    public ActivityTicketCategoryDaoImpl(
            JdbcTemplate jdbcTemplate,
            ActivityTicketCategoryMapper mapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.mapper = mapper;
    }

    @PostConstruct
    public void ensureTableExists() {
        jdbcTemplate.execute(createTableQuery);
        Integer hasAvailableCapacity = jdbcTemplate.queryForObject(
                checkAvailableCapacityColumnQuery,
                Integer.class);
        if (hasAvailableCapacity == null || hasAvailableCapacity == 0) {
            jdbcTemplate.execute(addAvailableCapacityColumnQuery);
        }
        jdbcTemplate.execute(backfillAvailableCapacityQuery);
        jdbcTemplate.execute(modifyAvailableCapacityColumnQuery);
    }

    @Override
    public List<ActivityTicketCategoryResponse> getAllTicketCategories() {

        return jdbcTemplate.query(getAllQuery, mapper);
    }

    @Override
    public List<ActivityTicketCategoryResponse>
            getTicketCategoriesByActivityId(String activityId) {

        return jdbcTemplate.query(
                getByActivityQuery, mapper, activityId);
    }

    @Override
    public ActivityTicketCategoryResponse getTicketCategoryById(String id) {

        List<ActivityTicketCategoryResponse> results =
                jdbcTemplate.query(getByIdQuery, mapper, id);

        return results.isEmpty() ? null : results.get(0);
    }

    @Override
    public void createTicketCategory(
            String id, ActivityTicketCategoryRequest request) {

        jdbcTemplate.update(
                createQuery,
                id,
                request.getActivityId(),
                request.getTier(),
                request.getPrice(),
                request.getCapacity(),
                request.getCapacity(),
                request.getPerks()
        );
    }

    @Override
    public boolean updateTicketCategory(
            String id, ActivityTicketCategoryRequest request) {

        return jdbcTemplate.update(
                updateQuery,
                request.getActivityId(),
                request.getTier(),
                request.getPrice(),
                request.getCapacity(),
                request.getCapacity(),
                request.getPerks(),
                id
        ) > 0;
    }

    @Override
    public boolean deleteTicketCategory(String id) {

        return jdbcTemplate.update(deleteQuery, id) > 0;
    }
}