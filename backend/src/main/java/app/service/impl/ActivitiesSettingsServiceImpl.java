
package app.service.impl;

import org.springframework.stereotype.Service;

import app.dao.ActivitiesSettingsDao;
import app.dto.ActivitiesSettingsResponse;
import app.service.ActivitiesSettingsService;

@Service
public class ActivitiesSettingsServiceImpl
        implements ActivitiesSettingsService {

    private final ActivitiesSettingsDao activitiesSettingsDao;

    public ActivitiesSettingsServiceImpl(
            ActivitiesSettingsDao activitiesSettingsDao) {

        this.activitiesSettingsDao = activitiesSettingsDao;
    }

    @Override
    public ActivitiesSettingsResponse getActivitiesSettings(
            Long vendorCategoryId) {

        ActivitiesSettingsResponse response =
                new ActivitiesSettingsResponse();

        response.setVendorCategoryId(vendorCategoryId);

        response.setContactInformation(
                activitiesSettingsDao.getContactInformation(vendorCategoryId)
        );

        response.setBusinessLocation(
                activitiesSettingsDao.getBusinessLocation(vendorCategoryId)
        );

        response.setBusinessHours(
                activitiesSettingsDao.getBusinessHours(vendorCategoryId)
        );

        response.setDashboardAccess(
                "This workspace shows only your activities account."
        );

        return response;
    }
}
