
package app.service.impl;

import org.springframework.stereotype.Service;

import app.dao.StoreOverviewDAO;
import app.entity.StoreOverviewResponse;
import app.service.StoreOverviewService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StoreOverviewServiceImpl implements StoreOverviewService {

    private final StoreOverviewDAO storeOverviewDAO;

    @Override
    public StoreOverviewResponse getStoreOverview(String vendorId) {

        return storeOverviewDAO.getStoreOverview(vendorId);
    }
}
