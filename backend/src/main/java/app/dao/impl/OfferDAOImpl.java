
package app.dao.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import app.dao.OfferDAO;
import app.entity.Offer;
import app.mapper.OfferRowMapper;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class OfferDAOImpl implements OfferDAO {

    private final JdbcTemplate jdbcTemplate;
    private final OfferRowMapper offerRowMapper;

    @Value("${offer.save}")
    private String saveQuery;

    @Value("${offer.findAll}")
    private String findAllQuery;

    @Value("${offer.findByOfferId}")
    private String findByOfferIdQuery;

    @Value("${offer.findByVendorId}")
    private String findByVendorIdQuery;

    @Value("${offer.update}")
    private String updateQuery;

    @Value("${offer.delete}")
    private String deleteQuery;

    @Override
    public int save(Offer offer) {

        return jdbcTemplate.update(saveQuery,
                offer.getOfferId(),
                offer.getVendorId(),
                offer.getOfferTitle(),
                offer.getOfferDescription(),
                offer.getDiscountType(),
                offer.getDiscountValue(),
                offer.getCouponCode(),
                offer.getMinimumOrderAmount(),
                offer.getStartDate(),
                offer.getEndDate(),
                offer.getStatus(),
                offer.getId(),
                offer.getStartTime(),
                offer.getEndTime(),
                offer.getValidAllDay(),
                offer.getSlotsLeft(),
                offer.getBookingRequired(),
                offer.getCreatedBy(),
                offer.getUpdatedAt(),
                offer.getUpdatedBy()
        );
    }

    @Override
    public List<Offer> findAll() {
        return jdbcTemplate.query(findAllQuery, offerRowMapper);
    }

    @Override
    public Offer findByOfferId(String offerId) {

        List<Offer> offers = jdbcTemplate.query(
                findByOfferIdQuery, offerRowMapper, offerId);

        return offers.isEmpty() ? null : offers.get(0);
    }

    @Override
    public List<Offer> findByVendorId(String vendorId) {
        return jdbcTemplate.query(
                findByVendorIdQuery, offerRowMapper, vendorId);
    }

    @Override
    public int update(Offer offer) {

        return jdbcTemplate.update(updateQuery,
                offer.getVendorId(),
                offer.getOfferTitle(),
                offer.getOfferDescription(),
                offer.getDiscountType(),
                offer.getDiscountValue(),
                offer.getCouponCode(),
                offer.getMinimumOrderAmount(),
                offer.getStartDate(),
                offer.getEndDate(),
                offer.getStatus(),
                offer.getId(),
                offer.getStartTime(),
                offer.getEndTime(),
                offer.getValidAllDay(),
                offer.getSlotsLeft(),
                offer.getBookingRequired(),
                offer.getCreatedBy(),
                offer.getUpdatedAt(),
                offer.getUpdatedBy(),
                offer.getOfferId()
        );
    }

    @Override
    public int deleteByOfferId(String offerId) {
        return jdbcTemplate.update(deleteQuery, offerId);
    }
}
