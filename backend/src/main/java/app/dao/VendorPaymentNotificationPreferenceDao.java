
package app.dao;

import app.dto.VendorPaymentNotificationPreferenceDto;

public interface VendorPaymentNotificationPreferenceDao {

    boolean updatePaymentNotificationPreferences(
            VendorPaymentNotificationPreferenceDto dto,
            String updatedBy);

    VendorPaymentNotificationPreferenceDto
            getPaymentNotificationPreferences(String vendorId);
}