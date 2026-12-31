package app.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import app.dao.VendorProfileSummaryDao;
import app.dto.VendorOnboardingProgressResponse;
import app.service.VendorOnboardingService;

@Service
public class VendorOnboardingServiceImpl implements VendorOnboardingService {

    @Autowired
    private VendorProfileSummaryDao vendorProfileSummaryDao;

    @Override
    public VendorOnboardingProgressResponse getOnboardingProgress(String vendorId) {

        VendorOnboardingProgressResponse response = new VendorOnboardingProgressResponse();

        // Check KYC completion
        boolean kycCompleted = vendorProfileSummaryDao.isKycCompleted(vendorId);

        // Check GST completion
        boolean gstCompleted = vendorProfileSummaryDao.isGstCompleted(vendorId);

        // Check Bank completion
        boolean bankCompleted = vendorProfileSummaryDao.isBankCompleted(vendorId);

        // Agreement completion will be integrated later
        boolean agreementCompleted = false;

        // Set response values
        response.setVendorId(vendorId);
        response.setKycCompleted(kycCompleted);
        response.setGstCompleted(gstCompleted);
        response.setBankCompleted(bankCompleted);
        response.setAgreementCompleted(agreementCompleted);

        // Check overall profile completion
        response.setProfileCompleted(
                kycCompleted &&
                        gstCompleted &&
                        bankCompleted &&
                        agreementCompleted);

        return response;
    }
}