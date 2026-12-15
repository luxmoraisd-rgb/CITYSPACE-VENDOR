
package app.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import app.dao.OfferDAO;
import app.entity.Offer;
import app.service.OfferService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OfferServiceImpl implements OfferService {

    private final OfferDAO offerDAO;

    @Override
    public int createOffer(Offer offer) {
        return offerDAO.save(offer);
    }

    @Override
    public List<Offer> getAllOffers() {
        return offerDAO.findAll();
    }

    @Override
    public Offer getOfferById(String offerId) {
        return offerDAO.findByOfferId(offerId);
    }

    @Override
    public List<Offer> getOffersByVendorId(String vendorId) {
        return offerDAO.findByVendorId(vendorId);
    }

    @Override
    public int updateOffer(Offer offer) {
        return offerDAO.update(offer);
    }

    @Override
    public int deleteOffer(String offerId) {
        return offerDAO.deleteByOfferId(offerId);
    }
}
