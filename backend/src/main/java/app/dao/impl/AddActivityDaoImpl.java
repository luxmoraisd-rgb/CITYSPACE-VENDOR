
package app.dao.impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.AddActivityDao;
import app.dto.AddActivityRequest;
import app.dto.AddActivityResponse;
import app.mapper.AddActivityMapper;

@Repository
public class AddActivityDaoImpl implements AddActivityDao {

    private final JdbcTemplate jdbcTemplate;
    private final AddActivityMapper addActivityMapper;

    @Value("${activity.sequence.create}")
    private String createSequenceQuery;

    @Value("${activity.sequence.initialize}")
    private String initializeSequenceQuery;

    @Value("${activity.sequence.next}")
    private String nextSequenceQuery;

    @Value("${activity.sequence.current}")
    private String currentSequenceQuery;

    @Value("${activity.add.insert}")
    private String insertActivityQuery;

    @Value("${activity.add.get.by.id}")
    private String getActivityByIdQuery;

    @Value("${activity.add.get.by.vendor}")
    private String getActivitiesByVendorQuery;

    @Value("${activity.add.update}")
    private String updateActivityQuery;

    @Value("${activity.add.delete}")
    private String deleteActivityQuery;

    @Value("${activity.add.check.childTableColumn}")
    private String checkChildTableColumnQuery;

    @Value("${activity.add.delete.child.ticketCategories}")
    private String deleteChildTicketCategoriesQuery;

    @Value("${activity.add.delete.child.slots}")
    private String deleteChildSlotsQuery;

    @Value("${activity.add.delete.child.policies}")
    private String deleteChildPoliciesQuery;

    @Value("${activity.add.delete.child.offers}")
    private String deleteChildOffersQuery;

    @Value("${activity.add.delete.child.images}")
    private String deleteChildImagesQuery;

    @Value("${activity.add.delete.child.workingHours}")
    private String deleteChildWorkingHoursQuery;

    @Value("${activity.add.delete.child.bookings}")
    private String deleteChildBookingsQuery;
    
   
    public AddActivityDaoImpl(
            JdbcTemplate jdbcTemplate,
            AddActivityMapper addActivityMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.addActivityMapper = addActivityMapper;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AddActivityResponse addActivity(AddActivityRequest request) {

        jdbcTemplate.execute(createSequenceQuery);
        jdbcTemplate.update(initializeSequenceQuery);
        jdbcTemplate.update(nextSequenceQuery);

        Integer sequence = jdbcTemplate.queryForObject(
                currentSequenceQuery, Integer.class);

        String activityId = String.format("CSACT%03d", sequence);

        String resolvedVenue = request.getVenue() != null ? request.getVenue() : "";
        String resolvedLocation = (request.getLocation() != null && !request.getLocation().isBlank())
                ? request.getLocation()
                : resolvedVenue;
        BigDecimal resolvedPrice = request.getPrice() != null ? request.getPrice() : BigDecimal.ZERO;

        jdbcTemplate.update(
                insertActivityQuery,
                activityId,
                request.getVendorId(),
                request.getActivityTitle() != null ? request.getActivityTitle() : "",
                request.getCategory() != null ? request.getCategory() : "",
                request.getDescription() != null ? request.getDescription() : "",
                resolvedVenue,
                resolvedLocation,
                resolvedPrice,
                request.getDate(),
                request.getDay(),
                request.getImage() != null ? request.getImage() : "",
                request.getTags() != null ? request.getTags() : "",
                request.getDuration(),
                request.getMinParticipants(),
                request.getMaxParticipants(),
                request.getMeetingPoint() != null ? request.getMeetingPoint() : "",
                request.getLocationType() != null ? request.getLocationType() : ""
        );

        AddActivityResponse response = new AddActivityResponse();
        response.setActivityId(activityId);
        response.setVendorId(request.getVendorId());
        response.setActivityTitle(request.getActivityTitle());
        response.setCategory(request.getCategory());
        response.setMessage("Activity added successfully.");

        return response;
    }

    @Override
    public AddActivityResponse getActivityById(String activityId) {
        List<AddActivityResponse> results = jdbcTemplate.query(
                getActivityByIdQuery,
                addActivityMapper,
                activityId
        );

        if (results.isEmpty()) {
            throw new IllegalArgumentException(
                    "Activity not found: " + activityId);
        }

        return results.get(0);
    }

    @Override
    public List<AddActivityResponse> getActivitiesByVendorId(String vendorId) {
        return jdbcTemplate.query(
                getActivitiesByVendorQuery,
                addActivityMapper,
                vendorId
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AddActivityResponse updateActivity(String activityId, AddActivityRequest request) {
        String resolvedVenue = request.getVenue() != null ? request.getVenue() : "";
        String resolvedLocation = (request.getLocation() != null && !request.getLocation().isBlank())
                ? request.getLocation()
                : resolvedVenue;
        BigDecimal resolvedPrice = request.getPrice() != null ? request.getPrice() : BigDecimal.ZERO;

        int rowsAffected = jdbcTemplate.update(
                updateActivityQuery,
                request.getVendorId(),
                request.getActivityTitle() != null ? request.getActivityTitle() : "",
                request.getCategory() != null ? request.getCategory() : "",
                request.getDescription() != null ? request.getDescription() : "",
                resolvedVenue,
                resolvedLocation,
                resolvedPrice,
                request.getDate(),
                request.getDay(),
                request.getImage() != null ? request.getImage() : "",
                request.getTags() != null ? request.getTags() : "",
                request.getDuration(),
                request.getMinParticipants(),
                request.getMaxParticipants(),
                request.getMeetingPoint() != null ? request.getMeetingPoint() : "",
                request.getLocationType() != null ? request.getLocationType() : "",
                activityId
        );

        if (rowsAffected == 0) {
            throw new IllegalArgumentException("Activity not found: " + activityId);
        }

        AddActivityResponse updated = getActivityById(activityId);
        updated.setMessage("Activity updated successfully.");
        return updated;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteActivity(String activityId) {
        List<Map.Entry<String, String>> childDeletes = List.of(
                Map.entry("activity_ticket_categories", deleteChildTicketCategoriesQuery),
                Map.entry("activity_slots", deleteChildSlotsQuery),
                Map.entry("activity_policies", deleteChildPoliciesQuery),
                Map.entry("activity_offers", deleteChildOffersQuery),
                Map.entry("activity_images", deleteChildImagesQuery),
                Map.entry("activity_working_hours", deleteChildWorkingHoursQuery),
                Map.entry("activity_bookings", deleteChildBookingsQuery)
        );
        for (Map.Entry<String, String> entry : childDeletes) {
            Integer hasCol = jdbcTemplate.queryForObject(
                    checkChildTableColumnQuery,
                    Integer.class,
                    entry.getKey()
            );
            if (hasCol != null && hasCol > 0) {
                jdbcTemplate.update(entry.getValue(), activityId);
            }
        }
        return jdbcTemplate.update(deleteActivityQuery, activityId) > 0;
    }
}
