package app.service;

import app.dto.EmailOtpRequest;
import app.dto.VendorProfileRequest;

public interface VendorProfileService {

    void sendOtp(VendorProfileRequest request);

    void verifyOtp(EmailOtpRequest request);

    void saveProfile(String vendorId, String email);
}