
package app.dao.impl;

import java.util.List;
import java.util.UUID;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.ActivitySlotDao;
import app.dto.ActivitySlotRequest;
import app.dto.ActivitySlotResponse;
import app.mapper.ActivitySlotMapper;

@Repository
public class ActivitySlotDaoImpl implements ActivitySlotDao {

    private final JdbcTemplate jdbcTemplate;
    private final ActivitySlotMapper activitySlotMapper;

    @Value("${activity.slot.create.table}")
    private String createTableQuery;

    @Value("${activity.slot.check.activity}")
    private String checkActivityQuery;

    @Value("${activity.slot.insert}")
    private String insertSlotQuery;

    @Value("${activity.slot.get.by.activity}")
    private String getSlotsByActivityIdQuery;

    @Value("${activity.slot.get.by.id}")
    private String getSlotByIdQuery;

    @Value("${activity.slot.update}")
    private String updateSlotQuery;

    @Value("${activity.slot.delete}")
    private String deleteSlotQuery;

    public ActivitySlotDaoImpl(
            JdbcTemplate jdbcTemplate,
            ActivitySlotMapper activitySlotMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.activitySlotMapper = activitySlotMapper;
    }

    @PostConstruct
    public void ensureTableExists() {
        jdbcTemplate.execute(createTableQuery);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ActivitySlotResponse addSlot(ActivitySlotRequest request) {

        // Check whether activity exists
        Integer count = jdbcTemplate.queryForObject(
                checkActivityQuery,
                Integer.class,
                request.getActivityId()
        );

        if (count == null || count == 0) {
            throw new IllegalArgumentException(
                    "Activity not found: " + request.getActivityId());
        }

        // Validate time range
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new IllegalArgumentException(
                    "End time must be after start time.");
        }

        // Generate unique slot ID
        String slotId = UUID.randomUUID().toString();

        // Set default values
        Integer availableSeats = request.getCapacity();

        String status = (request.getStatus() == null
                || request.getStatus().isBlank())
                ? "Available"
                : request.getStatus();

        // Insert slot
        jdbcTemplate.update(
                insertSlotQuery,
                slotId,
                request.getActivityId(),
                request.getSlotDate(),
                request.getStartTime(),
                request.getEndTime(),
                request.getCapacity(),
                availableSeats,
                status
        );

        ActivitySlotResponse response = new ActivitySlotResponse();

        response.setSlotId(slotId);
        response.setActivityId(request.getActivityId());
        response.setSlotDate(request.getSlotDate());
        response.setStartTime(request.getStartTime());
        response.setEndTime(request.getEndTime());
        response.setCapacity(request.getCapacity());
        response.setAvailableSeats(availableSeats);
        response.setStatus(status);
        response.setMessage("Activity slot added successfully.");

        return response;
    }

    @Override
    public List<ActivitySlotResponse> getSlotsByActivityId(
            String activityId) {

        return jdbcTemplate.query(
                getSlotsByActivityIdQuery,
                activitySlotMapper,
                activityId
        );
    }

    @Override
    public ActivitySlotResponse getSlotById(String slotId) {

        List<ActivitySlotResponse> results = jdbcTemplate.query(
                getSlotByIdQuery,
                activitySlotMapper,
                slotId
        );

        if (results.isEmpty()) {
            throw new IllegalArgumentException(
                    "Activity slot not found: " + slotId);
        }

        return results.get(0);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ActivitySlotResponse updateSlot(String slotId, ActivitySlotRequest request) {
        Integer count = jdbcTemplate.queryForObject(
                checkActivityQuery,
                Integer.class,
                request.getActivityId()
        );
        if (count == null || count == 0) {
            throw new IllegalArgumentException("Activity not found: " + request.getActivityId());
        }
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new IllegalArgumentException("End time must be after start time.");
        }
        String status = (request.getStatus() == null || request.getStatus().isBlank())
                ? "Available"
                : request.getStatus();

        int rowsAffected = jdbcTemplate.update(
                updateSlotQuery,
                request.getActivityId(),
                request.getSlotDate(),
                request.getStartTime(),
                request.getEndTime(),
                request.getCapacity(),
                slotId,
                request.getCapacity(),
                status,
                slotId
        );
        if (rowsAffected == 0) {
            throw new IllegalArgumentException("Activity slot not found: " + slotId);
        }

        ActivitySlotResponse response = getSlotById(slotId);
        response.setMessage("Activity slot updated successfully.");
        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteSlot(String slotId) {
        return jdbcTemplate.update(deleteSlotQuery, slotId) > 0;
    }
}
