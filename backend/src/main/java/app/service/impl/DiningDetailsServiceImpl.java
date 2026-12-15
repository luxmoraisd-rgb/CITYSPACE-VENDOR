package app.service.impl;

import app.dao.DiningDetailsDao;
import app.dto.DiningDetailsRequest;
import app.entity.DiningDetails;
import app.service.DiningDetailsService;

import app.util.CloudinaryImageUtil;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class DiningDetailsServiceImpl implements DiningDetailsService {

    private final DiningDetailsDao diningDetailsDao;
    
    private final CloudinaryImageUtil cloudinaryImageUtil;

    public DiningDetailsServiceImpl(
            DiningDetailsDao diningDetailsDao,
           
            CloudinaryImageUtil cloudinaryImageUtil) {
        this.diningDetailsDao = diningDetailsDao;
       
        this.cloudinaryImageUtil = cloudinaryImageUtil;
    }

    @Override
    public DiningDetails getDiningDetails(String vendorId) {
        if (vendorId == null || vendorId.isBlank()) {
            throw new IllegalArgumentException("Vendor ID is required");
        }
        DiningDetails details = diningDetailsDao.getDiningDetails(vendorId);
        if (details != null && StringUtils.hasText(details.getRestaurantLogo())) {
            details.setRestaurantLogo(cloudinaryImageUtil.toSignedUrl(details.getRestaurantLogo()));
        }
        return details;
    }

    @Override
    @Transactional
    public boolean updateDiningDetails(String vendorId, DiningDetailsRequest request) {
        if (vendorId == null || vendorId.isBlank()) {
            throw new IllegalArgumentException("Vendor ID is required");
        }

        if (request == null || request.restaurantName() == null || request.restaurantName().isBlank()) {
            throw new IllegalArgumentException("Restaurant name is required");
        }

        String resolvedLogo = StringUtils.hasText(request.restaurantLogo())
                ? cloudinaryImageUtil.uploadIfDataUrl(
                        request.restaurantLogo(),
                        "cityspace/dining/" + vendorId.trim() + "/logo")
                : null;

        DiningDetailsRequest normalizedRequest = new DiningDetailsRequest(
                request.restaurantName(),
                request.restaurantType(),
                request.airConditioning(),
                request.tableBookingCharges(),
                request.businessDescription(),
                request.cuisineTypes(),
                request.foodPreference(),
                request.diningServices(),
                request.restaurantAddress(),
                request.city(),
                request.area(),
                request.state(),
                request.pinCode(),
                request.latitude(),
                request.longitude(),
                request.tableConfiguration(),
                request.openingDaysHours(),
                request.shortDescription(),
                resolvedLogo
        );

        int result = diningDetailsDao.updateDiningDetails(vendorId, normalizedRequest);
        if (result == 0) {
            result = diningDetailsDao.insertDiningDetails(vendorId, normalizedRequest);
        }

        if (result == 0) {
            throw new IllegalStateException("Unable to save Dining details");
        }

        
        return true;
    }
}
