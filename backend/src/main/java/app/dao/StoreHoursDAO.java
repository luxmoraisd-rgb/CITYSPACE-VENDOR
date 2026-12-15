package app.dao;

import java.util.List;
import app.entity.StoreHours;

public interface StoreHoursDAO {

    int saveOrUpdate(StoreHours storeHours);

    List<StoreHours> findByVendorId(String vendorId);

    int deleteByVendorId(String vendorId);
}