package app.service.impl;

import org.springframework.stereotype.Service;

import app.dao.VendorBookingNotificationDao;
import app.dto.BookingNotificationPreferenceDto;
import app.service.VendorBookingNotificationService;

@Service
public class VendorBookingNotificationServiceImpl
        implements VendorBookingNotificationService {

    private final VendorBookingNotificationDao notificationDao;

    public VendorBookingNotificationServiceImpl(
            VendorBookingNotificationDao notificationDao) {
        this.notificationDao = notificationDao;
    }

    @Override
    public BookingNotificationPreferenceDto getBookingNotificationPreferences(
            String vendorId) {
        return notificationDao.getBookingNotificationPreferences(vendorId);
    }

    @Override
    public boolean updateBookingNotificationPreferences(
            BookingNotificationPreferenceDto dto) {
        return notificationDao.updateBookingNotificationPreferences(
                dto, dto.getVendorId());
    }
}
