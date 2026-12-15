package app.service.impl;

import org.springframework.stereotype.Service;

import app.dao.VendorPaymentNotificationPreferenceDao;
import app.dto.VendorPaymentNotificationPreferenceDto;
import app.service.VendorPaymentNotificationPreferenceService;

@Service
public class VendorPaymentNotificationPreferenceServiceImpl
        implements VendorPaymentNotificationPreferenceService {

    private final VendorPaymentNotificationPreferenceDao notificationDao;

    public VendorPaymentNotificationPreferenceServiceImpl(
            VendorPaymentNotificationPreferenceDao notificationDao) {
        this.notificationDao = notificationDao;
    }

    @Override
    public boolean updatePaymentNotificationPreferences(
            VendorPaymentNotificationPreferenceDto dto) {
        return notificationDao.updatePaymentNotificationPreferences(
                dto, dto.getVendorId());
    }

    @Override
    public VendorPaymentNotificationPreferenceDto
            getPaymentNotificationPreferences(String vendorId) {
        return notificationDao.getPaymentNotificationPreferences(vendorId);
    }
}
