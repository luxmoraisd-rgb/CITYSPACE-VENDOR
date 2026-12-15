
package app.service;

import app.dto.VendorPaymentNotificationPreferenceDto;

public interface VendorPaymentNotificationPreferenceService {

    boolean updatePaymentNotificationPreferences(
            VendorPaymentNotificationPreferenceDto dto);

    VendorPaymentNotificationPreferenceDto
            getPaymentNotificationPreferences(String vendorId);
}