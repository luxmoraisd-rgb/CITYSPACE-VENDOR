
package app.dao.impl;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import app.dao.ActivityOfferDao;
import app.dto.ActivityOfferRequest;
import app.dto.ActivityOfferResponse;
import app.mapper.ActivityOfferMapper;

@Repository
public class ActivityOfferDaoImpl implements ActivityOfferDao {

    private final JdbcTemplate jdbcTemplate;
    private final ActivityOfferMapper activityOfferMapper;

    @Value("${activity.offer.create.table}")
    private String createTableQuery;

    @Value("${activity.offer.check.activity}")
    private String checkActivityQuery;

    @Value("${activity.offer.insert}")
    private String insertOfferQuery;

    @Value("${activity.offer.get.all}")
    private String getAllOffersQuery;

    @Value("${activity.offer.get.by.id}")
    private String getOfferByIdQuery;

    @Value("${activity.offer.update}")
    private String updateOfferQuery;

    @Value("${activity.offer.delete}")
    private String deleteOfferQuery;

    public ActivityOfferDaoImpl(
            JdbcTemplate jdbcTemplate,
            ActivityOfferMapper activityOfferMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.activityOfferMapper = activityOfferMapper;
    }

    @PostConstruct
    public void ensureTableExists() {
        jdbcTemplate.execute(createTableQuery);
    }

    // ADD OFFER
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ActivityOfferResponse addOffer(ActivityOfferRequest request) {

        Integer activityCount = jdbcTemplate.queryForObject(
                checkActivityQuery,
                Integer.class,
                request.getActivityId());

        if (activityCount == null || activityCount == 0) {
            throw new IllegalArgumentException(
                    "Activity not found: " + request.getActivityId());
        }

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {

            PreparedStatement ps = connection.prepareStatement(
                    insertOfferQuery,
                    Statement.RETURN_GENERATED_KEYS);

            ps.setString(1, request.getActivityId());
            ps.setString(2, request.getOfferTitle());
            ps.setString(3, request.getDescription());
            ps.setDate(4, java.sql.Date.valueOf(request.getStartDate()));
            ps.setDate(5, java.sql.Date.valueOf(request.getEndDate()));
            ps.setObject(6, request.getSlotsLeft());
            ps.setBoolean(7, request.isBookingRequired());
            ps.setString(8, request.getStatus());

            return ps;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();

        if (generatedId == null) {
            throw new IllegalStateException(
                    "Failed to generate offer ID.");
        }

        return getOfferById(generatedId.longValue());
    }

    // GET ALL OFFERS BY ACTIVITY ID
    @Override
    public List<ActivityOfferResponse> getOffersByActivityId(
            String activityId) {

        return jdbcTemplate.query(
                getAllOffersQuery,
                activityOfferMapper,
                activityId);
    }

    // GET OFFER BY OFFER ID
    @Override
    public ActivityOfferResponse getOfferById(Long offerId) {

        List<ActivityOfferResponse> results = jdbcTemplate.query(
                getOfferByIdQuery,
                activityOfferMapper,
                offerId);

        return results.isEmpty() ? null : results.get(0);
    }

    // UPDATE OFFER
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ActivityOfferResponse updateOffer(
            Long offerId,
            ActivityOfferRequest request) {

        int rowsAffected = jdbcTemplate.update(
                updateOfferQuery,
                request.getOfferTitle(),
                request.getDescription(),
                request.getStartDate(),
                request.getEndDate(),
                request.getSlotsLeft(),
                request.isBookingRequired(),
                request.getStatus(),
                offerId,
                request.getActivityId());

        if (rowsAffected == 0) {
            return null;
        }

        return getOfferById(offerId);
    }

    // DELETE OFFER
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteOffer(Long offerId) {

        int rowsAffected = jdbcTemplate.update(
                deleteOfferQuery,
                offerId);

        return rowsAffected > 0;
    }
}
