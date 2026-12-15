
package app.dao;

import java.util.List;
import app.entity.Offer;

public interface OfferDAO {

    int save(Offer offer);

    List<Offer> findAll();

    Offer findByOfferId(String offerId);

    List<Offer> findByVendorId(String vendorId);

    int update(Offer offer);

    int deleteByOfferId(String offerId);
}
