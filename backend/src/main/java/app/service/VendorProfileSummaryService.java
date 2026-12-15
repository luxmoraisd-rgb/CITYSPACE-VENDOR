package app.service;

import app.dto.VendorProfileSummaryResponse;

public interface VendorProfileSummaryService {

    VendorProfileSummaryResponse getProfileSummary(String vendorId);
}