package app.service;

import app.dto.VendorOnboardingProgressResponse;

public interface VendorOnboardingService {

    VendorOnboardingProgressResponse getOnboardingProgress(String vendorId);
}