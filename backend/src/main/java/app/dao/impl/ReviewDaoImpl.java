
package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.ReviewDao;
import app.dto.ReviewResponseDto;
import app.dto.VendorStoreDetailsDto;
import app.dto.OverallVendorRatingDto;
import app.mapper.ReviewRowMapper;
import app.mapper.VendorStoreDetailsRowMapper;
import app.mapper.OverallVendorRatingRowMapper;

@Repository
public class ReviewDaoImpl implements ReviewDao {

    private final JdbcTemplate jdbcTemplate;
    private final ReviewRowMapper reviewRowMapper;
    private final VendorStoreDetailsRowMapper vendorStoreDetailsRowMapper;
    private final OverallVendorRatingRowMapper overallVendorRatingRowMapper;

    @Value("${review.getVendorStoreDetails}")
    private String getVendorStoreDetailsSql;

    @Value("${review.getReviews}")
    private String getReviewsSql;

    @Value("${review.replyToReview}")
    private String replyToReviewSql;

    @Value("${review.getOverallVendorRating}")
    private String getOverallVendorRatingSql;

    public ReviewDaoImpl(
            JdbcTemplate jdbcTemplate,
            ReviewRowMapper reviewRowMapper,
            VendorStoreDetailsRowMapper vendorStoreDetailsRowMapper,
            OverallVendorRatingRowMapper overallVendorRatingRowMapper) {

        this.jdbcTemplate = jdbcTemplate;
        this.reviewRowMapper = reviewRowMapper;
        this.vendorStoreDetailsRowMapper = vendorStoreDetailsRowMapper;
        this.overallVendorRatingRowMapper = overallVendorRatingRowMapper;
    }

    @Override
    public VendorStoreDetailsDto getVendorStoreDetails(String eventId) {

        List<VendorStoreDetailsDto> result = jdbcTemplate.query(
                getVendorStoreDetailsSql,
                vendorStoreDetailsRowMapper,
                eventId
        );

        return result.isEmpty() ? null : result.get(0);
    }

    @Override
    public List<ReviewResponseDto> getReviews(String eventId) {

        return jdbcTemplate.query(
                getReviewsSql,
                reviewRowMapper,
                eventId
        );
    }

    @Override
    public int replyToReview(
            String reviewId,
            String eventId,
            String reply) {

        return jdbcTemplate.update(
                replyToReviewSql,
                reply,
                reviewId,
                eventId
        );
    }

    @Override
    public OverallVendorRatingDto getOverallVendorRating(
            String vendorId) {

        return jdbcTemplate.queryForObject(
                getOverallVendorRatingSql,
                overallVendorRatingRowMapper,
                vendorId,
                vendorId
        );
    }
}
