package app.service.impl;

import app.dao.StoreDetailsDao;
import app.dto.StoreDetailsRequest;
import app.service.StoreDetailsService;

import app.util.CloudinaryImageUtil;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StoreDetailsServiceImpl implements StoreDetailsService {

    private final StoreDetailsDao storeDetailsDao;
   
    private final CloudinaryImageUtil cloudinaryImageUtil;

    public StoreDetailsServiceImpl(
            StoreDetailsDao storeDetailsDao,
           
            CloudinaryImageUtil cloudinaryImageUtil) {
        this.storeDetailsDao = storeDetailsDao;
       
        this.cloudinaryImageUtil = cloudinaryImageUtil;
    }

    @Override
    @Transactional
    public boolean updateStoreDetails(
            String vendorId,
            StoreDetailsRequest request) {

        if (vendorId == null || vendorId.isBlank()) {
            throw new IllegalArgumentException("Vendor ID is required");
        }

        if (request == null) {
            throw new IllegalArgumentException("Request body is required");
        }

        if (request.storeName() == null ||
                request.storeName().isBlank()) {
            throw new IllegalArgumentException("Store name is required");
        }

        if (request.city() == null || request.city().isBlank()) {
            throw new IllegalArgumentException("City is required");
        }

        if (request.postalCode() == null ||
                request.postalCode().isBlank()) {
            throw new IllegalArgumentException("Postal code is required");
        }

        String resolvedLogo = (request.storeLogo() != null && !request.storeLogo().isBlank())
                ? cloudinaryImageUtil.uploadIfDataUrl(
                        request.storeLogo(),
                        "cityspace/stores/" + vendorId.trim() + "/logo")
                : request.storeLogo();

        StoreDetailsRequest normalizedRequest = new StoreDetailsRequest(
                request.storeName(),
                request.businessType(),
                request.storeDescription(),
                request.storeCategory(),
                request.mainCategory(),
                request.subcategories(),
                request.orderProcessingTime(),
                request.returnPolicy(),
                request.cancellationPolicy(),
                request.giftWrapping(),
                request.streetAddress(),
                request.addressType(),
                request.city(),
                request.area(),
                request.state(),
                request.postalCode(),
                request.latitude(),
                request.longitude(),
                request.workingDaysHours(),
                resolvedLogo
        );

        int result = storeDetailsDao.updateStoreDetails(
                vendorId,
                normalizedRequest
        );

        if (result == 0) {
            throw new IllegalArgumentException(
                    "Store details not found for vendor ID: " + vendorId
            );
        }

       
        return true;
    }
}
