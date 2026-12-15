
package app.dao;

import java.util.List;

import app.dto.ActivitiesSettingsResponse;

public interface ActivitiesSettingsDao {

    ActivitiesSettingsResponse.ContactInformation getContactInformation(
            Long vendorCategoryId);

    ActivitiesSettingsResponse.BusinessLocation getBusinessLocation(
            Long vendorCategoryId);

    List<ActivitiesSettingsResponse.BusinessHours> getBusinessHours(
            Long vendorCategoryId);
}
