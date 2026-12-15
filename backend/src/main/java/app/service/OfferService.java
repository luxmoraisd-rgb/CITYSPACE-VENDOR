
package app.service;

import java.util.List;
import app.entity.Offer;

public interface OfferService {

    int createOffer(Offer offer);

    List<Offer> getAllOffers();

    Offer getOfferById(String offerId);

    List<Offer> getOffersByVendorId(String vendorId);

    int updateOffer(Offer offer);

    int deleteOffer(String offerId);
}