
package app.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import app.dao.StoreHoursDAO;
import app.entity.StoreHours;
import app.service.StoreHoursService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StoreHoursServiceImpl implements StoreHoursService {

    private final StoreHoursDAO storeHoursDAO;

    @Override
    public int saveOrUpdateHours(StoreHours storeHours) {

        return storeHoursDAO.saveOrUpdate(storeHours);
    }

    @Override
    public List<StoreHours> getStoreHours(String vendorId) {

        return storeHoursDAO.findByVendorId(vendorId);
    }

    @Override
    public int deleteStoreHours(String vendorId) {

        return storeHoursDAO.deleteByVendorId(vendorId);
    }
}