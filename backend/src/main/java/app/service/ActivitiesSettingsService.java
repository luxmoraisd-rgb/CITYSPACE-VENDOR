
package app.service;

import app.dto.ActivitiesSettingsResponse;

public interface ActivitiesSettingsService {

    ActivitiesSettingsResponse getActivitiesSettings(Long vendorCategoryId);

}
